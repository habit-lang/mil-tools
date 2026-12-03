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

/** A base class for primitives that convert a Flag to a Word. 
 */
public abstract class PrimFtoW extends PrimSing {

    /** Default constructor.
     */
    public PrimFtoW(String id, BlockType blockType, int purity) {
        super(id, blockType, purity);
    }

    /** Primitive semantics: operators from Flag to Word. 
     */
    public abstract long op(boolean b);

    void exec(PrintWriter out, int fp, Value[] stack)
      throws Failure { stack[fp] = new WordValue(op(stack[fp].getBool())); }

    /** Perform constant folding for a boolean-valued unary primitive. 
     */
    Code fold(boolean n) {
        MILProgram.report("constant folding for " + getId());
        return PrimCall.done(op(n));
      }
}
