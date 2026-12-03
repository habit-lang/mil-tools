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

/** A simple class for writing type and scheme values into a String. 
 */
public class StringTypeWriter extends PrefixTypeWriter {

    public StringTypeWriter(Prefix prefix) {
        super(prefix);
        chooseNames();
      }

    StringBuilder buf = new StringBuilder();

    public void write(String s) { buf.append(s); }

    public String toString() { return buf.toString(); }

    public void reset() { buf.setLength(0); }
}
