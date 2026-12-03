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

/** Represents a polymorphic type scheme that includes a quantifier
 *  prefix. 
 */
public class Forall extends Scheme {

    private Prefix prefix;

    private Type type;

    /** Default constructor.
     */
    public Forall(Prefix prefix, Type type) {
        this.prefix = prefix;
        this.type = type;
    }

    /** Test to see if this type scheme is monomorphic. 
     */
    public Type isMonomorphic() { return null; }

    /** Test whether two type schemes are alpha equivalent. 
     */
    public boolean alphaEquiv(Scheme right) {
        return prefix.isEmpty()
             ? right.alphaType(this.type, null)
             : right.alphaForall(this, new TGenCorresp());
      }

    /** Test whether this type scheme is alpha equivalent to the
     *  given Forall type scheme. 
     */
    boolean alphaForall(Forall left, TGenCorresp corresp) { return this.type.alphaType(left.type, corresp); }

    /** Test whether this type is alpha equivalent to another
     *  type, by checking to see if the two type skeletons are equal, possibly
     *  with some correspondence between the TGen objects in the two types.
     *  We use the names left and right to keep track of which types were on
     *  the left and the right in the original alphaEquiv() call so that we
     *  can build the TGenCorresp in a consistent manner. 
     */
    boolean alphaType(Type left, TGenCorresp corresp) { return this.type.alphaType(left, corresp); }

    /** Output a printable representation of this type scheme on the specified
     *  TypeWriter. 
     */
    public String toString(int prec, StringTypeWriter tw) {
        tw.writeQuantifiers();
        return type.toString(prec, tw);
      }

    /** Create a fresh instance of this type scheme, allocating an environment
     *  of new type variables as necessary for Forall schemes. 
     */
    public Type instantiate() { return (prefix.numGenerics()>0)
        ? type.with(prefix.instantiate())
        : type; }

    public Prefix getPrefix() { return prefix; }

    public Type getType() { return type; }

    /** Find the list of unbound type variables in this type scheme using
     *  an accumulating parameter tvs. 
     */
    public TVars tvars(TVars tvs) { return type.tvars(tvs); }

    /** Find the canonical version of a type with respect to the given TypeSet;
     *  this should only be used with monomorphic types that do not contain any
     *  TGen values. 
     */
    Type canonType(TypeSet set) { debug.Internal.error("canon on Forall"); return null; }

    /** Calculate a new version of this type scheme with canonical
     *  components. 
     */
    Scheme canonScheme(TypeSet set) { return instantiate().canonType(set).generalize(); }

    /** Apply the given substitution to this type skeleton. 
     */
    Type apply(TVarSubst s) { debug.Internal.error("Unable to specialize type scheme");
        return null; }

    /** Construct a substitution by matching this (potentially polymorphic)
     *  Scheme against a monomorphic instance. 
     */
    TVarSubst specializingSubst(TVar[] generics, Type inst) {
        Type[] tenv = prefix.instantiate();
        if (tenv.length!=generics.length || !type.match(tenv, inst, null)) {
          debug.Internal.error("specializingSubst fails on Forall");
        }
        return TVarSubst.make(generics, tenv);
      }

    /** Return the representation vector for values of this type. 
     */
    Type[] repCalc(Type[] tenv) {
        if (!prefix.isEmpty()) {
          debug.Internal.error("repCalc on quantified type scheme");
        }
        return type.repCalc(tenv);
      }
}
