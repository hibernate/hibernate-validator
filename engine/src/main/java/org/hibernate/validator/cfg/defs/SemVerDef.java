package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.SemVer;

/**
 * Constraint definition for {@link SemVer}.
 *
 * @author Koen Aers
 * @since 10.0
 */
@Incubating
public class SemVerDef extends ConstraintDef<SemVerDef, SemVer> {

	public SemVerDef() {
		super( SemVer.class );
	}
}
