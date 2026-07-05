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

package com.puppycrawl.tools.checkstyle.checks.hexagonal.domain.model;

/**
 * Input model for hexagonal metrics and size validation use cases.
 *
 * @param violationType slice type that should be processed
 * @param checkName check name or id
 * @param filePath source file path under validation
 * @param messageKey violation message key
 * @param measuredLength measured method size
 * @param maxAllowedLength configured max allowed size
 * @param elementName method or constructor name
 * @param sourceReferenceId adapter-managed source reference id
 * @param messageArguments violation message arguments
 */
public record CheckRequest(ViolationType violationType,
                           String checkName,
                           String filePath,
                           String messageKey,
                           int measuredLength,
                           int maxAllowedLength,
                           String elementName,
                           String sourceReferenceId,
                           Object[] messageArguments) {
}
