/*******************************************************************************
 * Copyright (c) 2016, 2019 itemis AG (http://www.itemis.eu) and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.xtext.example.domainmodel.ui.quickfix;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.common.types.JvmConstructor;
import org.eclipse.xtext.common.types.JvmDeclaredType;
import org.eclipse.xtext.common.types.JvmFormalParameter;
import org.eclipse.xtext.common.types.JvmMember;
import org.eclipse.xtext.common.types.JvmOperation;
import org.eclipse.xtext.common.types.JvmType;
import org.eclipse.xtext.common.types.JvmTypeParameter;
import org.eclipse.xtext.common.types.JvmTypeReference;
import org.eclipse.xtext.common.types.TypesFactory;
import org.eclipse.xtext.common.types.util.TypeReferences;
import org.eclipse.xtext.example.domainmodel.domainmodel.DomainmodelFactory;
import org.eclipse.xtext.example.domainmodel.domainmodel.Entity;
import org.eclipse.xtext.example.domainmodel.domainmodel.Feature;
import org.eclipse.xtext.example.domainmodel.domainmodel.Operation;
import org.eclipse.xtext.example.domainmodel.validation.IssueCodes;
import org.eclipse.xtext.ui.editor.model.IXtextDocument;
import org.eclipse.xtext.ui.editor.model.edit.IModificationContext;
import org.eclipse.xtext.ui.editor.quickfix.Fix;
import org.eclipse.xtext.ui.editor.quickfix.IssueResolutionAcceptor;
import org.eclipse.xtext.util.Strings;
import org.eclipse.xtext.validation.Issue;
import org.eclipse.xtext.xbase.XBlockExpression;
import org.eclipse.xtext.xbase.XConstructorCall;
import org.eclipse.xtext.xbase.XThrowExpression;
import org.eclipse.xtext.xbase.XbaseFactory;
import org.eclipse.xtext.xbase.jvmmodel.IJvmModelAssociations;
import org.eclipse.xtext.xbase.typesystem.override.IResolvedOperation;
import org.eclipse.xtext.xbase.typesystem.override.OverrideHelper;
import org.eclipse.xtext.xbase.typesystem.override.ResolvedFeatures;
import org.eclipse.xtext.xbase.ui.quickfix.XbaseQuickfixProvider;

import com.google.inject.Inject;

/**
 * Custom quickfixes. See https://www.eclipse.org/Xtext/documentation/310_eclipse_support.html#quick-fixes
 */
public class DomainmodelQuickfixProvider extends XbaseQuickfixProvider {
	@Inject
	private IJvmModelAssociations associations;

	@Inject
	private OverrideHelper overrideHelper;

	@Inject
	private TypeReferences typeReferences;

	@Fix(org.eclipse.xtext.xbase.validation.IssueCodes.CLASS_MUST_BE_ABSTRACT)
	public void quickfixForClassMustBeAbstract(final Issue issue, IssueResolutionAcceptor acceptor) {
		acceptor.accept(issue, "Add unimplemented methods", "Add unimplemented methods", "Entity.gif",
				(EObject element, IModificationContext context) -> addUnimplementedMethods((Entity) element, issue));
		acceptor.accept(issue, "Make entity abstract",
				"Make entity abstract", "Entity.gif",
			(EObject element, IModificationContext context) -> ((Entity) element).setAbstract(true)
		);
	}

	private void addUnimplementedMethods(Entity entity, Issue issue) {
		String[] operationUris = issue.getData();
		if (operationUris == null) {
			return;
		}
		EObject inferredType = associations.getPrimaryJvmElement(entity);
		if (!(inferredType instanceof JvmDeclaredType)) {
			throw new IllegalStateException("Could not find inferred JVM type for entity " + entity.getName());
		}
		ResolvedFeatures resolvedFeatures = overrideHelper.getResolvedFeatures((JvmDeclaredType) inferredType);
		for (String operationUri : operationUris) {
			EObject candidate = entity.eResource().getResourceSet().getEObject(URI.createURI(operationUri), true);
			if (candidate instanceof JvmOperation) {
				addOperation(entity, (JvmOperation) candidate, resolvedFeatures);
			}
		}
	}

	private void addOperation(Entity entity, JvmOperation declaration, ResolvedFeatures resolvedFeatures) {
		IResolvedOperation resolvedOperation = resolvedFeatures.getResolvedOperation(declaration);
		Operation operation = DomainmodelFactory.eINSTANCE.createOperation();
		operation.setName(declaration.getSimpleName());
		EcoreUtil.Copier copier = new EcoreUtil.Copier();
		for (JvmTypeParameter typeParameter : declaration.getTypeParameters()) {
			operation.getTypeParameters().add((JvmTypeParameter) copier.copy(typeParameter));
		}
		operation.setType((JvmTypeReference) copier.copy(
				resolvedOperation.getResolvedReturnType().toJavaCompliantTypeReference()));

		for (int i = 0; i < declaration.getParameters().size(); i++) {
			JvmFormalParameter sourceParameter = declaration.getParameters().get(i);
			JvmFormalParameter parameter = TypesFactory.eINSTANCE.createJvmFormalParameter();
			parameter.setName(sourceParameter.getName());
			parameter.setParameterType((JvmTypeReference) copier.copy(
					resolvedOperation.getResolvedParameterTypes().get(i).toJavaCompliantTypeReference()));
			operation.getParams().add(parameter);
		}
		copier.copyReferences();

		XBlockExpression body = XbaseFactory.eINSTANCE.createXBlockExpression();
		XThrowExpression throwExpression = XbaseFactory.eINSTANCE.createXThrowExpression();
		XConstructorCall constructorCall = XbaseFactory.eINSTANCE.createXConstructorCall();
		constructorCall.setConstructor(findUnsupportedOperationConstructor(entity));
		throwExpression.setExpression(constructorCall);
		body.getExpressions().add(throwExpression);
		operation.setBody(body);
		entity.getFeatures().add(operation);
	}

	private JvmConstructor findUnsupportedOperationConstructor(Entity context) {
		JvmType type = typeReferences.findDeclaredType(UnsupportedOperationException.class, context);
		if (type instanceof JvmDeclaredType) {
			for (JvmMember member : ((JvmDeclaredType) type).getMembers()) {
				if (member instanceof JvmConstructor && ((JvmConstructor) member).getParameters().isEmpty()) {
					return (JvmConstructor) member;
				}
			}
		}
		throw new IllegalStateException("Could not resolve the no-argument UnsupportedOperationException constructor");
	}

	@Fix(IssueCodes.INVALID_TYPE_NAME)
	public void fixTypeName(Issue issue, IssueResolutionAcceptor acceptor) {
		acceptor.accept(issue, "Capitalize name", "Capitalize name of '" + issue.getData()[0] + "'", "upcase.png", // exemplary textual modification
				(IModificationContext context) -> {
					IXtextDocument xtextDocument = context.getXtextDocument();
					String firstLetter = xtextDocument.get(issue.getOffset(), 1);
					xtextDocument.replace(issue.getOffset(), 1, Strings.toFirstUpper(firstLetter));
				});
	}

	@Fix(IssueCodes.INVALID_FEATURE_NAME)
	public void fixFeatureName(Issue issue, IssueResolutionAcceptor acceptor) {
		acceptor.accept(issue, "Uncapitalize name", "Uncapitalize name of '" + issue.getData()[0] + "'", "upcase.png", // exemplary semantic modification
				(EObject element, IModificationContext context) -> ((Feature) element).setName(Strings.toFirstLower(issue.getData()[0])));
	}

	@Fix(IssueCodes.MISSING_TYPE)
	public void createReferenceType(Issue issue, IssueResolutionAcceptor acceptor) {
		createLinkingIssueResolutions(issue, acceptor);
	}
}
