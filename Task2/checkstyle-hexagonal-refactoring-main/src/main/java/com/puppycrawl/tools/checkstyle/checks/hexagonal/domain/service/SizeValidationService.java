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

package com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.service;

import java.util.List;

import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.CheckRequest;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationResult;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model.ViolationType;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.port.in.SizeViolationCheckUseCase;
import com.puppycrawl.tools.checkstyle.checks.hexagonal.port.out.ViolationReporterPort;

/**
 * Domain service for size validation use case.
 */
public class SizeValidationService implements SizeViolationCheckUseCase {

    /** Output port for reporting. */
    private final ViolationReporterPort violationReporterPort;

    /**
     * Creates service instance.
     *
     * @param violationReporterPort output port implementation
     */
    public SizeValidationService(ViolationReporterPort violationReporterPort) {
        this.violationReporterPort = violationReporterPort;
    }

    @Override
    public List<ViolationResult> validate(CheckRequest request) {
        final List<ViolationResult> violations;
        if (request.violationType() == ViolationType.SIZE) {
            if (request.messageArguments() != null) {
                final ViolationResult violation = new ViolationResult(
                    request.violationType(),
                    request.messageKey(),
                    request.messageArguments(),
                    request.sourceReferenceId());
                violations = List.of(violation);
            }
            else if (request.measuredLength() > request.maxAllowedLength()) {
                final ViolationResult violation = new ViolationResult(
                    request.violationType(),
                    request.messageKey(),
                    new Object[] {
                        request.measuredLength(),
                        request.maxAllowedLength(),
                        request.elementName(),
                    },
                    request.sourceReferenceId());
                violations = List.of(violation);
            }
            else {
                violations = List.of();
            }
        }
        else {
            violations = List.of();
        }
        violationReporterPort.report(violations);
        return violations;
    }
}
