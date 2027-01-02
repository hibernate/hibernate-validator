package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.UnicodeScript;

/**
 * Constraint definition for {@link UnicodeScript}.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@Incubating
public class UnicodeScriptDef extends ConstraintDef<UnicodeScriptDef, UnicodeScript> {

	public UnicodeScriptDef() {
		super( UnicodeScript.class );
	}

	public UnicodeScriptDef value(Character.UnicodeScript... value) {
		addParameter( "value", value );
		return this;
	}
}
