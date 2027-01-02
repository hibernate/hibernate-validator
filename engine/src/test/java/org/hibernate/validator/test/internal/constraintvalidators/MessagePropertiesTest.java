package org.hibernate.validator.test.internal.constraintvalidators;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import javax.money.MonetaryAmount;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Negative;
import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.bean.BeanReference;
import org.hibernate.validator.constraints.Alphabetic;
import org.hibernate.validator.constraints.Alphanumeric;
import org.hibernate.validator.constraints.BIC;
import org.hibernate.validator.constraints.Base64;
import org.hibernate.validator.constraints.CodePointLength;
import org.hibernate.validator.constraints.Contains;
import org.hibernate.validator.constraints.CreditCardNumber;
import org.hibernate.validator.constraints.Currency;
import org.hibernate.validator.constraints.DateTimeFormat;
import org.hibernate.validator.constraints.EAN;
import org.hibernate.validator.constraints.Encoding;
import org.hibernate.validator.constraints.EndsWith;
import org.hibernate.validator.constraints.Finite;
import org.hibernate.validator.constraints.Hexadecimal;
import org.hibernate.validator.constraints.IBAN;
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.ISSN;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.LowerCase;
import org.hibernate.validator.constraints.LuhnCheck;
import org.hibernate.validator.constraints.Mod10Check;
import org.hibernate.validator.constraints.Mod11Check;
import org.hibernate.validator.constraints.Normalized;
import org.hibernate.validator.constraints.NotCompromised;
import org.hibernate.validator.constraints.NullOrNotBlank;
import org.hibernate.validator.constraints.NullOrNotEmpty;
import org.hibernate.validator.constraints.Numeric;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.hibernate.validator.constraints.PasswordPolicy;
import org.hibernate.validator.constraints.PasswordStrength;
import org.hibernate.validator.constraints.Port;
import org.hibernate.validator.constraints.Range;
import org.hibernate.validator.constraints.ScriptAssert;
import org.hibernate.validator.constraints.StartsWith;
import org.hibernate.validator.constraints.Trimmed;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UUID;
import org.hibernate.validator.constraints.UnicodeScript;
import org.hibernate.validator.constraints.UniqueElements;
import org.hibernate.validator.constraints.UpperCase;
import org.hibernate.validator.constraints.ar.CUIL;
import org.hibernate.validator.constraints.ar.CUIT;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.hibernate.validator.constraints.br.RENAVAM;
import org.hibernate.validator.constraints.br.TituloEleitoral;
import org.hibernate.validator.constraints.it.CodiceFiscale;
import org.hibernate.validator.constraints.it.PartitaIVA;
import org.hibernate.validator.constraints.pl.NIP;
import org.hibernate.validator.constraints.pl.PESEL;
import org.hibernate.validator.constraints.pl.REGON;
import org.hibernate.validator.constraints.py.RUC;
import org.hibernate.validator.constraints.ru.INN;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorInitializationContext;
import org.hibernate.validator.spi.password.CompromisedPasswordChecker;
import org.hibernate.validator.spi.password.CompromisedPasswordResult;
import org.hibernate.validator.spi.password.PasswordPolicyBuilder;
import org.hibernate.validator.spi.password.PasswordPolicyDefinition;
import org.hibernate.validator.spi.password.PasswordStrengthEstimator;
import org.hibernate.validator.spi.password.PasswordStrengthResult;
import org.hibernate.validator.testutil.ConstraintViolationAssert;

import org.junit.jupiter.api.Test;

import org.javamoney.moneta.Money;

/**
 * Test that all the messages of all the constraints are properly interpolated for all the supported locales.
 *
 * @author Guillaume Smet
 */
public class MessagePropertiesTest {

	private static final List<Locale> ALL_SUPPORTED_LOCALES = Arrays.asList(
			Locale.forLanguageTag( "ar" ),
			Locale.forLanguageTag( "cs" ),
			Locale.forLanguageTag( "da" ),
			Locale.forLanguageTag( "de" ),
			Locale.forLanguageTag( "en" ),
			Locale.forLanguageTag( "es" ),
			Locale.forLanguageTag( "fa" ),
			Locale.forLanguageTag( "fr" ),
			Locale.forLanguageTag( "hu" ),
			Locale.forLanguageTag( "it" ),
			Locale.forLanguageTag( "ja" ),
			Locale.forLanguageTag( "kk" ),
			Locale.forLanguageTag( "ko" ),
			Locale.forLanguageTag( "mn-MN" ),
			Locale.forLanguageTag( "nl" ),
			Locale.forLanguageTag( "pl" ),
			Locale.forLanguageTag( "pt-BR" ),
			Locale.forLanguageTag( "ro" ),
			Locale.forLanguageTag( "ru" ),
			Locale.forLanguageTag( "sk" ),
			Locale.forLanguageTag( "tr" ),
			Locale.forLanguageTag( "uk" ),
			Locale.forLanguageTag( "zh-CN" ),
			Locale.forLanguageTag( "zh-TW" ),
			Locale.forLanguageTag( "zh" )
	);

	@Test
	public void testMessageProperties() throws NoSuchMethodException, SecurityException {
		List<String> invalidMessages = new ArrayList<>();

		for ( Locale locale : ALL_SUPPORTED_LOCALES ) {
			Validator validator = Validation.byProvider( HibernateValidator.class )
					.configure()
					.defaultLocale( locale )
					.addBeanConfigurer( context -> {
						context.define( PasswordStrengthEstimator.class,
								BeanReference.ofInstance( password -> PasswordStrengthResult.simple( 0, "weak" ) ) );
						context.define( CompromisedPasswordChecker.class,
								BeanReference.ofInstance( password -> CompromisedPasswordResult.simple( 1 ) ) );
					} )
					.buildValidatorFactory()
					.getValidator();

			Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean() );

			ConstraintViolationAssert.assertThat( violations )
					.containsOnlyViolations(
							violationOf( AssertFalse.class ),
							violationOf( AssertTrue.class ),
							violationOf( DecimalMax.class ),
							violationOf( DecimalMin.class ),
							violationOf( Digits.class ),
							violationOf( Email.class ),
							violationOf( Future.class ),
							violationOf( FutureOrPresent.class ),
							violationOf( Max.class ),
							violationOf( Min.class ),
							violationOf( Negative.class ),
							violationOf( NegativeOrZero.class ),
							violationOf( NotBlank.class ),
							violationOf( NotEmpty.class ),
							violationOf( NotNull.class ),
							violationOf( Null.class ),
							violationOf( Past.class ),
							violationOf( PastOrPresent.class ),
							violationOf( Pattern.class ),
							violationOf( Positive.class ),
							violationOf( PositiveOrZero.class ),
							violationOf( Size.class ),
							violationOf( CreditCardNumber.class ),
							violationOf( Currency.class ),
							violationOf( DateTimeFormat.class ),
							violationOf( EAN.class ),
							violationOf( Encoding.class ),
							violationOf( BIC.class ),
							violationOf( IBAN.class ),
							violationOf( Hexadecimal.class ),
							violationOf( ISBN.class ),
							violationOf( ISSN.class ),
							violationOf( Length.class ),
							violationOf( CodePointLength.class ),
							violationOf( Contains.class ),
							violationOf( LuhnCheck.class ),
							violationOf( Mod10Check.class ),
							violationOf( Mod11Check.class ),
							violationOf( Normalized.class ),
							violationOf( NullOrNotBlank.class ),
							violationOf( NullOrNotEmpty.class ),
							violationOf( Port.class ),
							violationOf( Range.class ),
							violationOf( Trimmed.class ),
							violationOf( UnicodeScript.class ),
							violationOf( UniqueElements.class ),
							violationOf( LowerCase.class ),
							violationOf( UpperCase.class ),
							violationOf( URL.class ),
							violationOf( CUIL.class ),
							violationOf( CUIT.class ),
							violationOf( CNPJ.class ),
							violationOf( CPF.class ),
							violationOf( RENAVAM.class ),
							violationOf( TituloEleitoral.class ),
							violationOf( CodiceFiscale.class ),
							violationOf( PartitaIVA.class ),
							violationOf( REGON.class ),
							violationOf( NIP.class ),
							violationOf( PESEL.class ),
							violationOf( RUC.class ),
							violationOf( INN.class ),
							violationOf( DurationMax.class ),
							violationOf( DurationMin.class ),
							violationOf( ScriptAssert.class ),
							violationOf( StartsWith.class ),
							violationOf( EndsWith.class ),
							violationOf( UUID.class ),
							violationOf( NotCompromised.class ),
							violationOf( PasswordStrength.class ),
							violationOf( PasswordPolicy.class ),
							violationOf( Alphabetic.class ),
							violationOf( Alphanumeric.class ),
							violationOf( Numeric.class ),
							violationOf( Base64.class ),
							violationOf( Finite.class )
					);

			collectInvalidMessages( locale, invalidMessages, violations );

			Set<ConstraintViolation<ParameterScriptAssertBean>> parameterScriptAssertBeanViolations = validator.forExecutables().validateParameters(
					new ParameterScriptAssertBean(), ParameterScriptAssertBean.class.getDeclaredMethod( "doTest", boolean.class ), new Object[] { false } );

			ConstraintViolationAssert.assertThat( parameterScriptAssertBeanViolations )
					.containsOnlyViolations(
							violationOf( ParameterScriptAssert.class ) );

			collectInvalidMessages( locale, invalidMessages, parameterScriptAssertBeanViolations );
		}

		if ( !invalidMessages.isEmpty() ) {
			throw new IllegalStateException( "Some messages are invalid:\n\t- " + String.join( "\n\t- ", invalidMessages ) + "\n" );
		}
	}

	private void collectInvalidMessages(Locale locale, List<String> invalidMessages, Set<? extends ConstraintViolation<?>> violations) {
		for ( ConstraintViolation<?> violation : violations ) {
			if ( violation.getMessage().contains( "{" ) ) {
				invalidMessages.add(
						"Message for constraint " + violation.getConstraintDescriptor().getAnnotation().annotationType() + " and locale " + locale
								+ " contains a curly brace: " + violation.getMessage() );
			}
			if ( violation.getMessage().contains( "$" ) ) {
				invalidMessages.add(
						"Message for constraint " + violation.getConstraintDescriptor().getAnnotation().annotationType() + " and locale " + locale
								+ " contains a dollar sign: " + violation.getMessage() );
			}
		}
	}

	@ScriptAssert(lang = "groovy", script = "_this.scriptAssert")
	private static class Bean {

		@AssertFalse
		private boolean assertFalse = true;

		@AssertTrue
		private boolean assertTrue = false;

		@DecimalMax("3")
		private double decimalMax = 4;

		@DecimalMin("3")
		private double decimalMin = 2;

		@Digits(integer = 1, fraction = 3)
		private BigDecimal digits = BigDecimal.valueOf( 13333.3333f );

		@Email
		private String email = "invalid";

		@Future
		private LocalDate future = LocalDate.of( 2010, 10, 4 );

		@FutureOrPresent
		private LocalDate futureOrPresent = LocalDate.of( 2010, 10, 4 );

		@Max(4)
		private int max = 6;

		@Min(4)
		private int min = 2;

		@Negative
		private int negative = 4;

		@NegativeOrZero
		private int negativeOrZero = 4;

		@NotBlank
		private String notBlank = "";

		@NotEmpty
		private List<String> notEmpty = Collections.emptyList();

		@NotNull
		private String notNull = null;

		@Null
		private String nullConstraint = "not null";

		@Past
		private LocalDate past = LocalDate.of( 2890, 10, 4 );

		@PastOrPresent
		private LocalDate pastOrPresent = LocalDate.of( 2890, 10, 4 );

		@Pattern(regexp = "[0-9]+")
		private String pattern = "invalid";

		@Positive
		private int positive = -4;

		@PositiveOrZero
		private int positiveOrZero = -4;

		@Size(min = 2, max = 4)
		private String size = "666666";

		@CreditCardNumber
		private String creditCardNumber = "invalid";

		@Currency("EUR")
		private MonetaryAmount currency = Money.of( 1000f, "USD" );

		@EAN
		private String ean = "invalid";

		@Encoding(charset = "US-ASCII")
		private String encoding = "\u00e9";

		@BIC
		private String bic = "invalid";

		@IBAN
		private String iban = "invalid";

		@Hexadecimal
		private String hexadecimal = "invalid-hex-!";

		@ISBN
		private String isbn = "invalid";

		@ISSN
		private String issn = "invalid";

		@Length(min = 2, max = 4)
		private String length = "666666";

		@CodePointLength(min = 2, max = 4)
		private String codePointLength = "666666";

		@Contains("xyz")
		private String contains = "no match here";

		@LuhnCheck
		private String luhnCheck = "4";

		@Mod10Check
		private String mod10Check = "4";

		@Mod11Check
		private String mod11Check = "4";

		@Normalized(form = java.text.Normalizer.Form.NFKC)
		private String normalized = "\uFE64script\uFE65";

		@NullOrNotBlank
		private String nullOrNotBlank = "   ";

		@NullOrNotEmpty
		private String nullOrNotEmpty = "";

		@Port
		private int port = 70000;

		@Range(min = 2, max = 4)
		private int range = 6;

		@Trimmed
		private String trimmed = " foo ";

		@UnicodeScript(Character.UnicodeScript.LATIN)
		private String unicodeScript = "\u0430";

		@UniqueElements
		private List<String> uniqueElements = Arrays.asList( "a", "a" );

		@LowerCase
		private String lowercase = "UPPERCASE";

		@UpperCase
		private String uppercase = "lowercase";

		@URL
		private String url = "invalid";

		@CUIL
		private String cuil = "invalid";

		@CUIT
		private String cuit = "invalid";

		@CNPJ
		private String cnpj = "invalid";

		@CPF
		private String cpf = "invalid";

		@RENAVAM
		private String renavam = "invalid";

		@TituloEleitoral
		private String tituloEleitoral = "invalid";

		@CodiceFiscale
		private String codiceFiscale = "invalid";

		@PartitaIVA
		private String partitaIva = "invalid";

		@REGON
		private String regon = "invalid";

		@NIP
		private String nip = "invalid";

		@PESEL
		private String pesel = "invalid";

		@RUC
		private String ruc = "invalid";

		@INN
		private String inn = "invalid";

		@DurationMax(days = 4, hours = 4, minutes = 4, millis = 4, nanos = 4)
		private Duration durationMax = Duration.ofDays( 8 );

		@DurationMin(days = 4, hours = 4, minutes = 4, millis = 4, nanos = 4)
		private Duration durationMin = Duration.ofDays( 2 );

		@StartsWith("abc")
		private String startsWith = "no match here";

		@EndsWith("xyz")
		private String endsWith = "no match here";

		@UUID
		private String uuid = "invalid";

		@DateTimeFormat(pattern = "dd-MM-yyyy")
		private String dateTimeFormat = "invalid";

		@NotCompromised
		private String notCompromised = "compromised";

		@PasswordStrength(min = 4)
		private String passwordStrength = "weak";

		@PasswordPolicy(FailingPolicy.class)
		private String passwordPolicy = "ab";

		@Alphabetic
		private String alphabetic = "invalid123";

		@Alphanumeric
		private String alphanumeric = "invalid!";

		@Numeric
		private String numeric = "invalid1";

		@Base64
		private String base64 = "invalid!";

		@Finite
		private Double finite = Double.NaN;

		@SuppressWarnings("unused")
		private boolean scriptAssert = false;
	}

	public static class FailingPolicy implements PasswordPolicyDefinition {
		@Override
		public void configure(PasswordPolicyBuilder builder, HibernateConstraintValidatorInitializationContext context) {
			builder.minLength( 8 );
		}
	}

	private static class ParameterScriptAssertBean {

		@ParameterScriptAssert(lang = "groovy", script = "test")
		public boolean doTest(boolean test) {
			return test;
		}
	}
}
