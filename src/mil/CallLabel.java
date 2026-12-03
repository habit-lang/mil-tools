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

class CallLabel extends Label {

    private Block b;

    /** Default constructor.
     */
    CallLabel(Block b) {
        this.b = b;
    }

    /** Return a string that can be used as a label for the generated code
     *  corresponding to this node. 
     */
    String label() { return "c" + num; }

    /** Return a string with the options (e.g., fillcolor) for displaying
     *  this CFG node. 
     */
    String dotAttrs() { return "style=filled, fillcolor=palegreen"; }

    /** Find the CFG successors for this Label. 
     */
    void findSuccs(CFG cfg) { succs = Label.noLabels; }

    /** Generate code for this Label within an enclosing LLVM function
     *  definition. 
     */
    llvm.Code toLLVMLabel(LLVMMap lm, VarMap vm, TempSubst s) {
        if (preds==null || preds.next!=null) {
          debug.Internal.error("CallLabel should have a unique predecessor");
        }
        // TODO: repeated nonUnits test on preds.args :-(
        llvm.Value[] vals = Atom.toLLVMValues(lm, vm, s, preds.args);
        llvm.Type    rt   = b.retType(lm);
        if (rt==llvm.Type.vd) {
          // Use CallVoid if block does not produce a value:
          return new llvm.CallVoid(true, lm.globalFor(b), vals,
                 new llvm.RetVoid());
        } else {
          // Otherwise use Call and allocate a register to hold the result:
          llvm.Local v = vm.reg(rt);
          return new llvm.Op(v,
                   new llvm.Call(true, v.getType(), lm.globalFor(b), vals),
                 new llvm.Ret(v));
        }
      }
}
