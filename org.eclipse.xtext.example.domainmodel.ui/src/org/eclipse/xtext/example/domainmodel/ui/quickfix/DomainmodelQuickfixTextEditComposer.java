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

public class DomainmodelQuickfixTextEditComposer extends DefaultTextEditComposer {

	// Entity quickfixes can affect existing whitespace, not just newly undefined regions.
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
		return formatEntityChanges ? SaveOptions.newBuilder().format().getOptions() : super.getSaveOptions();
	}
}
