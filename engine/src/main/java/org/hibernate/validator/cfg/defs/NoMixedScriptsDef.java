package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.NoMixedScripts;

/**
 * Constraint definition for {@link NoMixedScripts}.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@Incubating
public class NoMixedScriptsDef extends ConstraintDef<NoMixedScriptsDef, NoMixedScripts> {

	public NoMixedScriptsDef() {
		super( NoMixedScripts.class );
	}
}
