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

/** Represents a strongly connected component of MILAST objects. 
 */
public class MILASTSCC {

    /** Records the list of MILASTs in this binding group. 
     */
    private MILASTs bindings = null;

    /** Return the list of MILASTs in this scc. 
     */
    public MILASTs getBindings() {
        return bindings;
    }

    /** Add an MILAST to this scc. 
     */
    public void add(MILAST binding) {
        bindings = new MILASTs(binding, bindings);
      }

    /** Indicates if the bindings in this scc are recursive.  This flag
     *  is initialized to false but will be set to true if recursive
     *  bindings are discovered during dependency analysis.  If there
     *  are multiple bindings in this scc, then they must be mutually
     *  recursive (otherwise they would have been placed in different
     *  binding sccs) and this flag will be set to true. 
     */
    private boolean recursive = false;

    /** This method is called when a recursive binding is discovered
     *  during dependency analysis. 
     */
    void setRecursive() {
        recursive = true;
      }

    /** Return a boolean true if this is a recursive binding scc. 
     */
    public boolean isRecursive() {
        return recursive;
      }

    /** A list of the binding sccs on which this scc depends.  (This
     *  particular scc will not be included, so the graph of MILASTSCCs
     *  will not have any cycles in it.) 
     */
    private MILASTSCCs dependsOn = null;

    public MILASTSCCs getDependsOn() {
        return dependsOn;
    }

    /** Record a dependency between two binding sccs, avoiding self
     *  references and duplicate entries. 
     */
    static void addDependency(MILASTSCC from, MILASTSCC to) {
        if (from!=to && !find(to, from.dependsOn)) {
          from.dependsOn = new MILASTSCCs(to, from.dependsOn);
        }
      }

    /** Search for a specific binding scc within a given list. 
     */
    static boolean find(MILASTSCC scc, MILASTSCCs sccs) {
        for (; sccs!=null; sccs=sccs.next) {
          if (sccs.head==scc) {
              return true;
          }
        }
        return false;
      }
}
