/*******************************************************************************
 * Copyright (c) 2026 itemis AG (http://www.itemis.eu) and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.xtext.example.domainmodel.ui.quickfix;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.example.domainmodel.domainmodel.Entity;
import org.eclipse.xtext.example.domainmodel.domainmodel.PackageDeclaration;
import org.eclipse.xtext.resource.SaveOptions;
import org.eclipse.xtext.ui.editor.model.edit.DefaultTextEditComposer;

/**
 * Ensures model-based entity quickfixes are formatted across the affected entity or package.
 * Xtext invokes the formatter after semantic modifications, but its default serialization only formats undefined
 * whitespace. Entity quickfixes can reuse existing whitespace, so the affected subtree needs full formatting.
 *
 * @author Lorenzo Bettini
 */
public class DomainmodelQuickfixTextEditComposer extends DefaultTextEditComposer {

	private boolean formatEntityChanges;

	@Override
	protected void reset() {
		super.reset();
		formatEntityChanges = false;
	}

	@Override
	protected void recordObjectModification(EObject object) {
		if (object instanceof Entity) {
			formatEntityChanges = true;
			EObject serializationRoot = object;
			// Include the outermost package so its indentation and line-break rules are applied too.
			for (EObject container = object.eContainer(); container instanceof PackageDeclaration;
					container = container.eContainer()) {
				serializationRoot = container;
			}
			super.recordObjectModification(serializationRoot);
		} else {
			super.recordObjectModification(object);
		}
	}

	@Override
	protected SaveOptions getSaveOptions() {
		// Keep the default behavior for model changes unrelated to entity quickfixes.
		return formatEntityChanges ? SaveOptions.newBuilder().format().getOptions() : super.getSaveOptions();
	}
}
