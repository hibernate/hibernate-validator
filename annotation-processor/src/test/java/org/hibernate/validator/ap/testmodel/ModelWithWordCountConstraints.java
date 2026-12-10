package org.hibernate.validator.ap.testmodel;

import org.hibernate.validator.constraints.WordCount;

public class ModelWithWordCountConstraints {

	@WordCount(min = 2, max = 5)
	public String string;

	@WordCount(min = 2, max = 5)
	public CharSequence charSequence;

	@WordCount(min = 2, max = 5)
	public Integer integer;

	@WordCount(min = 2, max = 5)
	public int intPrimitive;
}
