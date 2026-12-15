package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.NoHiddenCharacters;

/**
 * A {@link NoHiddenCharacters} constraint definition.
 *
 * @author Andrea Boriero
 * @since 10.0
 */
@Incubating
public class NoHiddenCharactersDef extends ConstraintDef<NoHiddenCharactersDef, NoHiddenCharacters> {

	public NoHiddenCharactersDef() {
		super( NoHiddenCharacters.class );
	}

	public NoHiddenCharactersDef level(NoHiddenCharacters.Level level) {
		addParameter( "level", level );
		return this;
	}
}
