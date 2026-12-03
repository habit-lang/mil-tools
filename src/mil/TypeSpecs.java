/*
    Copyright 2018-26 Mark P Jones, Portland State University

    This file is part of mil-tools.

    mil-tools is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    mil-tools is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with mil-tools.  If not, see <https://www.gnu.org/licenses/>.
*/
package mil;
import compiler.*;
import core.*;
import java.io.PrintWriter;
import java.math.BigInteger;
import obdd.MaskTestPat;
import obdd.Pat;

/** Represents mappings (implemented as linked lists) that associate
 *  individual monomorphic instances, inst, of a known parameterized
 *  DataType with a corresponding specialized (non-parameterized)
 *  DataType. 
 */
class TypeSpecs {

    Type inst;

    DataType dt;

    TypeSpecs next;

    /** Default constructor.
     */
    TypeSpecs(Type inst, DataType dt, TypeSpecs next) {
        this.inst = inst;
        this.dt = dt;
        this.next = next;
    }
}
