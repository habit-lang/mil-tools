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
package core;
import compiler.*;
import java.math.BigInteger;
import lc.TopBindings;
import mil.*;

public class TypeFixityDecl extends FixityDecl {

    /** Default constructor.
     */
    public TypeFixityDecl(Position pos, Fixity fixity, String[] ids) {
        super(pos, fixity, ids);
    }

    public void processFixityDecl(Handler handler, TyconEnv env) {
        for (int i=0; i<ids.length; i++) {
          Tycon tycon = env.findTyconInThis(ids[i]);
          if (tycon==null) {
            handler.report(new TyconFixityFailure(pos, ids[i]));
          } else {
            tycon.declareFixity(handler, pos, fixity);
          }
        }
      }
}
