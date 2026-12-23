package org.hibernate.validator.ap.testmodel;

import org.hibernate.validator.constraints.br.NFeAccessKey;

public class ModelWithNFeAccessKeyConstraints {

	@NFeAccessKey
	private String string;

	@NFeAccessKey
	private CharSequence charSequence;

	@NFeAccessKey
	private Integer integer;

}
