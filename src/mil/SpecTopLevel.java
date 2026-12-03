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

/** Represents a request to specialize a TopLevel definition. 
 */
class SpecTopLevel extends SpecReq {

    /** The original TopLevel. 
     */
    private TopLevel torig;

    /** A specialized version of the TopLevel. 
     */
    private TopLevel tspec;

    /** Default constructor.
     */
    SpecTopLevel(TopLevel torig, TopLevel tspec) {
        this.torig = torig;
        this.tspec = tspec;
    }

    /** Complete the construction of a specialized version of a definition in the
     *  original program as specified by a specialization request. 
     */
    void specialize(MILSpec spec) { tspec.specialize(spec, torig); }
}
