package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.MultipleOf;

/**
 * Constraint definition for {@link MultipleOf}.
 * @author Koen Aers
 * @since 10.0
 */
@Incubating
public class MultipleOfDef extends ConstraintDef<MultipleOfDef, MultipleOf> {

	public MultipleOfDef() {
		super( MultipleOf.class );
	}

	public MultipleOfDef value(long value) {
		addParameter( "value", value );
		return this;
	}
}
