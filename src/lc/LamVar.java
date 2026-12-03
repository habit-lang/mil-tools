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
package lc;
import compiler.*;
import core.*;
import mil.*;

/** Represents a lambda-bound variable with an optional
 *  monomorphic type annotation. 
 */
class LamVar extends DefVar {

    private String id;

    private TypeExp texp;

    /** Default constructor.
     */
    LamVar(String id, TypeExp texp) {
        this.id = id;
        this.texp = texp;
    }

    /** Find an identifier associated with this variable. 
     */
    String getId() { return id; }

    /** Determine whether this variable can be referenced by the
     *  specified identifier. 
     */
    boolean answersTo(String id) { return id.equals(this.id); }
}
