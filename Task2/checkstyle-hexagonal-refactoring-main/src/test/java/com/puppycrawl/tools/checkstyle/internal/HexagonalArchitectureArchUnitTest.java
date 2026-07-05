///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.puppycrawl.tools.checkstyle.internal;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;

public class HexagonalArchitectureArchUnitTest {

    /** Domain package pattern. */
    private static final String DOMAIN_PACKAGE =
        "com.puppycrawl.tools.checkstyle.checks.hexagonal.domain..";

    /** Port package pattern. */
    private static final String PORT_PACKAGE =
        "com.puppycrawl.tools.checkstyle.checks.hexagonal.port..";

    /** Adapter package pattern. */
    private static final String ADAPTER_PACKAGE =
        "com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter..";

    /** Input adapter package pattern. */
    private static final String ADAPTER_IN_PACKAGE =
        "com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.in..";

    /** Output adapter package pattern. */
    private static final String ADAPTER_OUT_PACKAGE =
        "com.puppycrawl.tools.checkstyle.checks.hexagonal.adapter.out..";

    /** Metrics and size checks package patterns. */
    private static final String[] METRICS_AND_SIZE_CHECKS_PACKAGES = {
        "com.puppycrawl.tools.checkstyle.checks.metrics..",
        "com.puppycrawl.tools.checkstyle.checks.sizes..",
    };

    /** Imported classes for hexagonal checks and integrated checks. */
    private static final JavaClasses HEXAGONAL_AND_SLICE_CHECKS = new ClassFileImporter()
        .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
        .importPackages(
            "com.puppycrawl.tools.checkstyle.checks.hexagonal",
            "com.puppycrawl.tools.checkstyle.checks.metrics",
            "com.puppycrawl.tools.checkstyle.checks.sizes");

    /**
     * Predicate describing Checkstyle framework classes that must stay out of domain.
     */
    private static final DescribedPredicate<JavaClass> CHECKSTYLE_FRAMEWORK_CLASSES =
        new DescribedPredicate<>("be Checkstyle framework classes") {
            @Override
            public boolean test(JavaClass input) {
                final String fullName = input.getFullName();
                return fullName.startsWith("com.puppycrawl.tools.checkstyle.api.")
                    || "com.puppycrawl.tools.checkstyle.Main".equals(fullName)
                    || "com.puppycrawl.tools.checkstyle.Checker".equals(fullName)
                    || "com.puppycrawl.tools.checkstyle.TreeWalker".equals(fullName);
            }
        };

    @Test
    public void rule01DomainMustNotDependOnCheckstyleFramework() {
        final ArchRule rule = noClasses()
            .that()
            .resideInAnyPackage(DOMAIN_PACKAGE)
            .should()
            .dependOnClassesThat(CHECKSTYLE_FRAMEWORK_CLASSES)
            .as("RULE-01 Domain Must Not Depend On Checkstyle Framework");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule02PortsMustNotDependOnAdapters() {
        final ArchRule rule = noClasses()
            .that()
            .resideInAnyPackage(PORT_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(ADAPTER_PACKAGE)
            .as("RULE-02 Ports Must Not Depend On Adapters");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule03AdaptersMayDependOnPorts() {
        final ArchRule rule = classes()
            .that()
            .resideInAnyPackage(ADAPTER_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(PORT_PACKAGE)
            .as("RULE-03 Adapters May Depend On Ports");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule04DomainMustNotDependOnAdapters() {
        final ArchRule rule = noClasses()
            .that()
            .resideInAnyPackage(DOMAIN_PACKAGE)
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(ADAPTER_PACKAGE)
            .as("RULE-04 Domain Must Not Depend On Adapters");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule05IntegratedChecksMayDependOnAdapters() {
        final ArchRule rule = classes()
            .that()
            .resideInAnyPackage(METRICS_AND_SIZE_CHECKS_PACKAGES)
            .and()
            .haveNameMatching(".*(CyclomaticComplexityCheck|MethodLengthCheck"
                + "|ParameterNumberCheck)")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(ADAPTER_PACKAGE)
            .as("RULE-05 Checks May Depend On Adapters");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule06AdapterOutMayDependOnCheckstyleFramework() {
        final ArchRule rule = classes()
            .that()
            .resideInAnyPackage(ADAPTER_OUT_PACKAGE)
            .should()
            .dependOnClassesThat(CHECKSTYLE_FRAMEWORK_CLASSES)
            .as("RULE-06 Adapter-Out May Depend On Checkstyle Framework");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }

    @Test
    public void rule07AdapterInMayDependOnCheckstyleFramework() {
        final ArchRule rule = classes()
            .that()
            .resideInAnyPackage(ADAPTER_IN_PACKAGE)
            .should()
            .dependOnClassesThat(CHECKSTYLE_FRAMEWORK_CLASSES)
            .as("RULE-07 Adapter-In May Depend On Checkstyle Framework");

        rule.check(HEXAGONAL_AND_SLICE_CHECKS);
    }
}
