package org.hibernate.validator.constraints.br;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.constraints.br.NFeAccessKey.List;

/**
 * Validates that a {@code CharSequence} is a Brazilian NF-e access key
 * (Nota Fiscal Eletr\u00f4nica).
 * <p>
 * An access key has 44 characters without separators: ASCII digits, except for the first twelve
 * characters of the CNPJ, which may also be uppercase ASCII letters. The document model must be
 * {@code 55} and the last digit must match the modulo 11 checksum of the preceding characters.
 * <p>
 * The supported type is {@code CharSequence}. {@code null} values are considered valid.
 *
 * @author Matheus Pereira
 * @since 10.0
 */
@Documented
@Constraint(validatedBy = { })
@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
@Retention(RUNTIME)
@Repeatable(List.class)
@Incubating
public @interface NFeAccessKey {
	String message() default "{org.hibernate.validator.constraints.br.NFeAccessKey.message}";

	Class<?>[] groups() default { };

	Class<? extends Payload>[] payload() default { };

	/**
	 * Defines several {@code @NFeAccessKey} annotations on the same element.
	 */
	@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
	@Retention(RUNTIME)
	@Documented
	public @interface List {
		NFeAccessKey[] value();
	}
}
