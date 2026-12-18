package org.hibernate.validator.ap.testmodel;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.hibernate.validator.constraints.NoHiddenCharacters;

public class ModelWithNoHiddenCharactersConstraints {

	@NoHiddenCharacters
	public Collection<String> collection;

	@NoHiddenCharacters
	public List<String> list;

	@NoHiddenCharacters(level = NoHiddenCharacters.Level.STRICT)
	public Set<String> set;

	@NoHiddenCharacters
	public String string;

	@NoHiddenCharacters(level = NoHiddenCharacters.Level.STRICT)
	public CharSequence charSequence;
}
