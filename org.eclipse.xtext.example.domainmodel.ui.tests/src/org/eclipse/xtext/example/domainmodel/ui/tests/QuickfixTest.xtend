/*******************************************************************************
 * Copyright (c) 2018, 2020 itemis AG (http://www.itemis.eu) and others.
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * SPDX-License-Identifier: EPL-2.0
 *******************************************************************************/
package org.eclipse.xtext.example.domainmodel.ui.tests

import org.eclipse.xtext.testing.InjectWith
import org.eclipse.xtext.testing.XtextRunner
import org.eclipse.xtext.ui.testing.AbstractQuickfixTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

import static org.eclipse.xtext.example.domainmodel.validation.IssueCodes.INVALID_FEATURE_NAME
import static org.eclipse.xtext.example.domainmodel.validation.IssueCodes.INVALID_TYPE_NAME
import static org.eclipse.xtext.xbase.validation.IssueCodes.CLASS_MUST_BE_ABSTRACT
import static org.eclipse.xtext.xbase.validation.IssueCodes.IMPORT_UNUSED
import static org.eclipse.xtext.xbase.validation.IssueCodes.IMPORT_WILDCARD_DEPRECATED

import static extension org.eclipse.xtext.ui.testing.util.JavaProjectSetupUtil.createJavaProject

/**
 * @author miklossy - Initial contribution and API
 */
@RunWith(XtextRunner)
@InjectWith(DomainmodelUiInjectorProvider)
class QuickfixTest extends AbstractQuickfixTest {

	@Before def void setup() throws Exception {
		/*
		 * Xbase-based languages require java project
		 */
		project = projectName.createJavaProject.project
	}

	@Test def fix_invalid_entity_name() {
		'''
			entity blog {
			}
		'''.testQuickfixesOn(INVALID_TYPE_NAME, new Quickfix("Capitalize name", "Capitalize name of 'blog'", '''
			entity Blog {
			}
		'''))
	}

	@Test def fix_invalid_property_name() {
		'''
			entity Blog {
				Title : String
			}
		'''.testQuickfixesOn(INVALID_FEATURE_NAME, new Quickfix("Uncapitalize name", "Uncapitalize name of 'Title'", '''
			entity Blog {
				title : String
			}
		'''))
	}

	@Test def fix_invalid_operation_name() {
		'''
			entity Blog {
				title : String
				op SetTitle(String title) {}
			}
		'''.testQuickfixesOn(INVALID_FEATURE_NAME, new Quickfix("Uncapitalize name", "Uncapitalize name of 'SetTitle'", '''
			entity Blog {
				title : String
				op setTitle(String title) {}
			}
		'''))
	}

	@Test def fix_class_must_be_abstract() {
		'''
			entity Blog extends java.util.AbstractList<String> {
			}
		'''.testQuickfixesOn(CLASS_MUST_BE_ABSTRACT,
			new Quickfix("Add unimplemented methods", "Add unimplemented methods", '''
				entity Blog extends java.util.AbstractList<String> {
					op get(int index):String {
						throw new UnsupportedOperationException
					}
					op size():int {
						throw new UnsupportedOperationException
					}
				}
			'''),
			new Quickfix("Make entity abstract", "Make entity abstract", '''
				abstract entity Blog extends java.util.AbstractList<String> {
				}
			''')
		)
	}

	@Test def add_unimplemented_methods() {
		'''
			entity Blog implements java.lang.Runnable {
			}
		'''.testQuickfixesOn(CLASS_MUST_BE_ABSTRACT,
			new Quickfix("Add unimplemented methods", "Add unimplemented methods", '''
				entity Blog implements java.lang.Runnable {
					op run():void {
						throw new UnsupportedOperationException
					}
				}
			'''),
			new Quickfix("Make entity abstract", "Make entity abstract", '''
				abstract entity Blog implements java.lang.Runnable {
				}
			''')
		)
	}

	@Test def add_unimplemented_methods_with_generic_operations() {
		'''
			entity Blog implements java.util.List<String> {
			}
		'''.testQuickfixesOn(CLASS_MUST_BE_ABSTRACT,
			new Quickfix("Add unimplemented methods", "Add unimplemented methods", '''
				entity Blog implements java.util.List<String> {
					op add(String e):boolean {
						throw new UnsupportedOperationException
					}
					op add(int index, String element):void {
						throw new UnsupportedOperationException
					}
					op addAll(java.util.Collection<? extends String> c):boolean {
						throw new UnsupportedOperationException
					}
					op addAll(int index, java.util.Collection<? extends String> c):boolean {
						throw new UnsupportedOperationException
					}
					op clear():void {
						throw new UnsupportedOperationException
					}
					op contains(Object o):boolean {
						throw new UnsupportedOperationException
					}
					op containsAll(java.util.Collection<? extends Object> c):boolean {
						throw new UnsupportedOperationException
					}
					op get(int index):String {
						throw new UnsupportedOperationException
					}
					op indexOf(Object o):int {
						throw new UnsupportedOperationException
					}
					op isEmpty():boolean {
						throw new UnsupportedOperationException
					}
					op iterator():java.util.Iterator<String> {
						throw new UnsupportedOperationException
					}
					op lastIndexOf(Object o):int {
						throw new UnsupportedOperationException
					}
					op listIterator():java.util.ListIterator<String> {
						throw new UnsupportedOperationException
					}
					op listIterator(int index):java.util.ListIterator<String> {
						throw new UnsupportedOperationException
					}
					op remove(Object o):boolean {
						throw new UnsupportedOperationException
					}
					op remove(int index):String {
						throw new UnsupportedOperationException
					}
					op removeAll(java.util.Collection<? extends Object> c):boolean {
						throw new UnsupportedOperationException
					}
					op retainAll(java.util.Collection<? extends Object> c):boolean {
						throw new UnsupportedOperationException
					}
					op set(int index, String element):String {
						throw new UnsupportedOperationException
					}
					op size():int {
						throw new UnsupportedOperationException
					}
					op subList(int fromIndex, int toIndex):java.util.List<String> {
						throw new UnsupportedOperationException
					}
					op toArray():Object [] {
						throw new UnsupportedOperationException
					}
					op <T extends Object> toArray(T [] a):T [] {
						throw new UnsupportedOperationException
					}
				}
			'''),
			new Quickfix("Make entity abstract", "Make entity abstract", '''
				abstract entity Blog implements java.util.List<String> {
				}
			''')
		)
	}

	@Test def fix_class_must_be_abstract_in_package() {
		'''
			package examples {
				entity Worker implements java.lang.Runnable {
				}
			}
		'''.testQuickfixesOn(CLASS_MUST_BE_ABSTRACT,
			new Quickfix("Add unimplemented methods", "Add unimplemented methods", '''
				package examples {
					entity Worker implements java.lang.Runnable {
						op run():void {
							throw new UnsupportedOperationException
						}
					}
				}
			'''),
			new Quickfix("Make entity abstract", "Make entity abstract", '''
				package examples {
					abstract entity Worker implements java.lang.Runnable {
					}
				}
			''')
		)
	}

	@Test def fix_class_must_be_abstract_in_package_with_import() {
		val source = '''
			import java.util.List

			package examples {
				entity Worker implements List<String> {
				}
			}
		'''
		val document = getDocument(source)
		val issue = getValidationIssue(document, CLASS_MUST_BE_ABSTRACT)
		val makeAbstract = issueResolutionProvider.getResolutions(issue).findFirst [
			label == "Make entity abstract"
		]

		assertIssueResolutionResult('''
			import java.util.List

			package examples {
				abstract entity Worker implements List<String> {
				}
			}
		''', makeAbstract, source)
	}

	@Test def fix_unused_imports1() {
		'''
			import java.util.Date
			
			entity Blog {}
		'''.testQuickfixesOn(IMPORT_UNUSED,
			new Quickfix(
				"Organize imports",
				"Organizes the whole import section. Removes wildcard imports as well as duplicates and unused ones.",
				'''
					entity Blog {}
				'''
			)
		)
	}

	@Test def fix_unused_imports2() {
		'''
			import java.util.Date
			import java.util.List
			
			entity Blog {
				posts : List<Post>
			}
			
			entity Post {}
		'''.testQuickfixesOn(IMPORT_UNUSED,
			new Quickfix(
				"Organize imports",
				"Organizes the whole import section. Removes wildcard imports as well as duplicates and unused ones.",
				'''
					import java.util.List
					
					entity Blog {
						posts : List<Post>
					}
					
					entity Post {}
				'''
			)
		)
	}

	@Test def fix_wildcard_imports() {
		'''
			import java.util.*
			
			entity Blog {
				posts : List<Post>
			}
			
			entity Post {}
		'''.testQuickfixesOn(IMPORT_WILDCARD_DEPRECATED,
			new Quickfix(
				"Organize imports",
				"Organizes the whole import section. Removes wildcard imports as well as duplicates and unused ones.",
				'''
					import java.util.List
					
					entity Blog {
						posts : List<Post>
					}
					
					entity Post {}
				'''
			)
		)
	}
}