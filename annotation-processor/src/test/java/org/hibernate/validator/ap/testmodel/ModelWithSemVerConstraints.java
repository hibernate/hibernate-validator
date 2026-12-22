package org.hibernate.validator.ap.testmodel;

import org.hibernate.validator.constraints.SemVer;

public class ModelWithSemVerConstraints {

	@SemVer
	public String string;

	@SemVer
	public CharSequence charSequence;

	@SemVer
	public Integer integer;

	@SemVer
	public int intPrimitive;
}
