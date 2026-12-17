package org.hibernate.validator.ap.testmodel;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.hibernate.validator.constraints.UnicodeScript;

public class ModelWithUnicodeScriptConstraints {

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public String string;

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public StringBuilder stringBuilder;

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public Integer integer;

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public Collection<String> collection;

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public List<String> list;

	@UnicodeScript(Character.UnicodeScript.LATIN)
	public Set<String> set;

}
