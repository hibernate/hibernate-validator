package org.hibernate.validator.cfg.defs.br;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.br.NFeAccessKey;

/**
 * A {@link NFeAccessKey} constraint definition.
 *
 * @author Matheus Pereira
 * @since 10.0
 */
@Incubating
public class NFeAccessKeyDef extends ConstraintDef<NFeAccessKeyDef, NFeAccessKey> {

	public NFeAccessKeyDef() {
		super( NFeAccessKey.class );
	}
}
