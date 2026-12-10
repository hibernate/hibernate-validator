package org.hibernate.validator.cfg.defs;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.constraints.WordCount;

/**
 * A {@link WordCount} constraint definition.
 *
 * @author Koen Aers
 * @since 10.0
 */
@Incubating
public class WordCountDef extends ConstraintDef<WordCountDef, WordCount> {

	public WordCountDef() {
		super( WordCount.class );
	}

	public WordCountDef min(int min) {
		addParameter( "min", min );
		return this;
	}

	public WordCountDef max(int max) {
		addParameter( "max", max );
		return this;
	}
}
