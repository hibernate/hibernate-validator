package org.hibernate.validator.ap.testmodel;

import org.hibernate.validator.constraints.NoMixedScripts;

public class ModelWithNoMixedScriptsConstraints {

	@NoMixedScripts
	public String string;

	@NoMixedScripts
	public CharSequence charSequence;

	@NoMixedScripts
	public StringBuilder stringBuilder;

	@NoMixedScripts
	public Integer integer;

	@NoMixedScripts
	public char[] charArray;
}
