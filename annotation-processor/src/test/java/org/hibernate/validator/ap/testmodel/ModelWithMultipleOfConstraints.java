package org.hibernate.validator.ap.testmodel;

import java.math.BigInteger;

import org.hibernate.validator.constraints.MultipleOf;

public class ModelWithMultipleOfConstraints {

	@MultipleOf(3)
	public int intPrimitive;

	@MultipleOf(3)
	public Integer integer;

	@MultipleOf(3)
	public BigInteger bigInteger;

	@MultipleOf(3)
	public String string;

	@MultipleOf(3)
	public float floatPrimitive;
}
