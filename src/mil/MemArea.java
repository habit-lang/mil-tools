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

public class MemArea extends Area {

    /** The alignment for the area. 
     */
    private long alignment;

    /** The type of the area. 
     */
    private Type areaType;

    /** The type of the area's size. 
     */
    private Type size;

    /** Default constructor.
     */
    public MemArea(Position pos, String id, long alignment, Type areaType, Type size) {
        super(pos, id);
        this.alignment = alignment;
        this.areaType = areaType;
        this.size = size;
    }

    /** Stores an optional initializer for the area. 
     */
    private Atom init;

    /** Return the area initializer. 
     */
    public void setInit(Atom init) {
        this.init = init;
    }

    /** Find the list of Defns that this Defn depends on. 
     */
    Defns dependencies() { return (init==null)
        ? null
        : init.dependencies(null); }

    /** Display a printable representation of this definition on the
     *  specified PrintWriter. 
     */
    void dump(PrintWriter out) { dumpHeader(out, isEntrypoint); 
        out.print(id + " <- area " + areaType.toString(Fixity.ALWAYS));
        if (init!=null) {
          out.print(" " + init);
        }
        out.println(" aligned " + alignment);
      }

    /** Type check the body of this definition, but reporting rather than
     *  throwing an exception error if the given handler is not null. 
     */
    void checkBody(Handler handler)
      throws Failure {
        if (init!=null) {
         init.instantiate().unify(pos, Type.init(areaType));
        }
      }

    /** Calculate a generalized type for this binding, adding universal
     *  quantifiers for any unbound type variable in the inferred type.
     *  (There are no "fixed" type variables here because all MIL definitions
     *  are at the top level.) 
     */
    void generalizeType(Handler handler)
      throws Failure {
        // Validate declared type:
        Type inferred = (init==null) ? Tycon.word.asType() : Type.ref(areaType);
        if (declared!=null && !declared.alphaEquiv(inferred)) {
          throw new Failure(pos, "Declared type \"" + declared + "\" for \"" +
                                 id + "\" does not match inferred type \"" +
                                 inferred + "\"");
        }
        declared = inferred;
      }

    /** Collect the set of types in this AST fragment and replace them with
     *  canonical versions. 
     */
    void collect(TypeSet set) {
        areaType = areaType.canonType(set);
        if (declared!=null) { declared = declared.canonScheme(set); }
        if (init!=null)     { init.collect(set); }
      }

    /** Update all declared types with canonical versions. 
     */
    void canonDeclared(MILSpec spec) { declared = declared.canonScheme(spec);
        areaType = areaType.canonType(spec); }

    /** Test to determine if this is an appropriate definition to match the
     *  given type. 
     */
    MemArea isMemAreaOfType(Scheme inst) { return declared.alphaEquiv(inst) ? this : null; }

    /** Construct a stub to be filled in during specialization. 
     */
    MemArea(MemArea a, int num) {
        this(a.pos, mkid(a.id, num), a.alignment, a.areaType, a.size);
      }

    /** Generate a specialized version of an entry point.  This requires a
     *  monomorphic definition (to ensure that the required specialization is
     *  uniquely determined, and to allow the specialized version to share the
     *  same name as the original). 
     */
    Defn specializeEntry(MILSpec spec)
      throws Failure {
        Type t = declared.isMonomorphic();
        if (t!=null) {
          MemArea e = spec.specializedMemArea(this, t);
          e.id     = this.id;   // use the same name as in the original program
          return e;
        }
        throw new PolymorphicEntrypointFailure("area", this);
      }

    /** Return an Atom corresponding to a specialized version of this
     *  memory area under the given substitution.  (We do not currently
     *  allow memory areas with polymorphic types, so the substitution
     *  will have no effect here.  But we keep the plumbing, just in
     *  case it might be needed in future, for example, in connection
     *  with type expressions that are used to specify size and
     *  alignment. 
     */
    Atom specializeArea(MILSpec spec, Type inst) {
        return new TopArea(inst, spec.specializedMemArea(this, inst));
      }

    /** Fill in the initializer for this area with a specialized version of the
     *  original's initializer. 
     */
    void specialize(MILSpec spec, MemArea aorig) {
        // Although the area itself will have a monomorphic type, we still need
        // to ensure that specialization is applied to the initializer.
        debug.Log.println("MemArea specialize: " + aorig + " :: "
                         + aorig.declared + "  ~~>  " + this + " :: "
                         + this.declared);
        // Initializer may be null if this area has already been specialized
        this.init = (aorig.init==null)
                  ? null
                  : aorig.init.specializeAtom(spec, null, null);
      }

    void topLevelRepTransform(Handler handler, RepTypeSet set) {
        declared = Tycon.word.asType();
      }

    /** Rewrite the components of this definition to account for changes in
     *  representation. 
     */
    void repTransform(Handler handler, RepTypeSet set) {
        areaType = areaType.canonType(set);
        // TODO: following is likely unnecessary; always Word
        declared = declared.canonScheme(set);
        if (init!=null) {
          set.addInitializer(new Enter(init.repArg(set, null)[0],
                                       new TopArea(this)));
          init     = null; // Clear away initializer
          declared = null; // Reset "declared" type due to change in representation
        }
      }

    void inScopeOf(Handler handler, MILEnv milenv, AtomExp init)
      throws Failure { this.init = init.inScopeOf(handler, milenv, null); }

    /** Calculate a staticValue (which could be null) for each top level
     *  definition. 
     */
    void calcStaticValues(LLVMMap lm, llvm.Program prog) {
        BigInteger bigsize = size.getNat();
        if (bigsize==null || bigsize.signum()<0) {  // TODO: add upper bound test
          debug.Internal.error("Unable to determine size of area " + id);
        }
        llvm.Type at
          = new llvm.ArrayType(bigsize.longValue(), llvm.Type.i8);
        prog.add(
          new llvm.GlobalVarDefn(
            llvm.Mods.entry(isEntrypoint), id, at.defaultValue(), alignment));
        staticValue = calcStaticValue(id);
      }
}
