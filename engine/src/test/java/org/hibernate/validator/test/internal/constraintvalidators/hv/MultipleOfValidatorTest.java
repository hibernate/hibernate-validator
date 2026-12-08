package org.hibernate.validator.test.internal.constraintvalidators.hv;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigInteger;

import org.hibernate.validator.constraints.MultipleOf;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForShort;
import org.hibernate.validator.internal.util.annotation.ConstraintAnnotationDescriptor;

import org.junit.jupiter.api.Test;

/**
 * Tests for the {@link MultipleOf} constraint.
 *
 * @author Koen Aers
 */
public class MultipleOfValidatorTest {

	// --- null handling ---

	@Test
	public void nullIsValid() {
		MultipleOfValidatorForInteger validator = getMultipleOfValidatorForInteger( 3 );
		assertTrue( validator.isValid( null, null ) );
	}

	// --- Integer ---

	@Test
	public void integerMultiplesOf3() {
		MultipleOfValidatorForInteger validator = getMultipleOfValidatorForInteger( 3 );
		assertTrue( validator.isValid( 0, null ) );
		assertTrue( validator.isValid( 3, null ) );
		assertTrue( validator.isValid( 9, null ) );
		assertTrue( validator.isValid( -6, null ) );
		assertFalse( validator.isValid( 1, null ) );
		assertFalse( validator.isValid( 2, null ) );
		assertFalse( validator.isValid( -4, null ) );
	}

	@Test
	public void integerMultiplesOf5() {
		MultipleOfValidatorForInteger validator = getMultipleOfValidatorForInteger( 5 );
		assertTrue( validator.isValid( 0, null ) );
		assertTrue( validator.isValid( 5, null ) );
		assertTrue( validator.isValid( 25, null ) );
		assertTrue( validator.isValid( -10, null ) );
		assertFalse( validator.isValid( 1, null ) );
		assertFalse( validator.isValid( 7, null ) );
		assertFalse( validator.isValid( -3, null ) );
	}

	// --- Long ---

	@Test
	public void longMultiplesOf3() {
		MultipleOfValidatorForLong validator = getMultipleOfValidatorForLong( 3 );
		assertTrue( validator.isValid( null, null ) );
		assertTrue( validator.isValid( 9L, null ) );
		assertTrue( validator.isValid( -6L, null ) );
		assertFalse( validator.isValid( 7L, null ) );
	}

	// --- Byte ---

	@Test
	public void byteMultiplesOf3() {
		MultipleOfValidatorForByte validator = getMultipleOfValidatorForByte( 3 );
		assertTrue( validator.isValid( null, null ) );
		assertTrue( validator.isValid( (byte) 9, null ) );
		assertFalse( validator.isValid( (byte) 7, null ) );
	}

	// --- Short ---

	@Test
	public void shortMultiplesOf3() {
		MultipleOfValidatorForShort validator = getMultipleOfValidatorForShort( 3 );
		assertTrue( validator.isValid( null, null ) );
		assertTrue( validator.isValid( (short) 9, null ) );
		assertFalse( validator.isValid( (short) 7, null ) );
	}

	// --- BigInteger ---

	@Test
	public void bigIntegerMultiplesOf3() {
		MultipleOfValidatorForBigInteger validator = getMultipleOfValidatorForBigInteger( 3 );
		assertTrue( validator.isValid( null, null ) );
		assertTrue( validator.isValid( BigInteger.valueOf( 9 ), null ) );
		assertTrue( validator.isValid( BigInteger.valueOf( -12 ), null ) );
		assertFalse( validator.isValid( BigInteger.valueOf( 7 ), null ) );
	}

	// --- factory methods ---

	private MultipleOfValidatorForInteger getMultipleOfValidatorForInteger(long value) {
		MultipleOfValidatorForInteger validator = new MultipleOfValidatorForInteger();
		validator.initialize( getMultipleOfAnnotation( value ) );
		return validator;
	}

	private MultipleOfValidatorForLong getMultipleOfValidatorForLong(long value) {
		MultipleOfValidatorForLong validator = new MultipleOfValidatorForLong();
		validator.initialize( getMultipleOfAnnotation( value ) );
		return validator;
	}

	private MultipleOfValidatorForByte getMultipleOfValidatorForByte(long value) {
		MultipleOfValidatorForByte validator = new MultipleOfValidatorForByte();
		validator.initialize( getMultipleOfAnnotation( value ) );
		return validator;
	}

	private MultipleOfValidatorForShort getMultipleOfValidatorForShort(long value) {
		MultipleOfValidatorForShort validator = new MultipleOfValidatorForShort();
		validator.initialize( getMultipleOfAnnotation( value ) );
		return validator;
	}

	private MultipleOfValidatorForBigInteger getMultipleOfValidatorForBigInteger(long value) {
		MultipleOfValidatorForBigInteger validator = new MultipleOfValidatorForBigInteger();
		validator.initialize( getMultipleOfAnnotation( value ) );
		return validator;
	}

	private MultipleOf getMultipleOfAnnotation(long value) {
		ConstraintAnnotationDescriptor.Builder<MultipleOf> builder =
				new ConstraintAnnotationDescriptor.Builder<>( MultipleOf.class );
		builder.setAttribute( "value", value );
		return builder.build().getAnnotation();
	}
}
