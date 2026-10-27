package org.hibernate.validator.test.predefinedscope;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.pathWith;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.lang.annotation.ElementType;
import java.util.AbstractCollection;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.MessageInterpolator;
import jakarta.validation.Path;
import jakarta.validation.Path.Node;
import jakarta.validation.TraversableResolver;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.hibernate.validator.BaseHibernateValidatorConfiguration;
import org.hibernate.validator.PredefinedScopeHibernateValidator;
import org.hibernate.validator.PredefinedScopeHibernateValidatorConfiguration;
import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.cfg.defs.PositiveDef;
import org.hibernate.validator.metadata.BeanMetaDataClassNormalizer;
import org.hibernate.validator.spi.cfg.ConstraintMappingContributor;
import org.hibernate.validator.testutil.TestForIssue;

import org.junit.jupiter.api.Test;

@TestForIssue(jiraKey = "HV-1667")
public class PredefinedScopeValidatorFactoryTest {

	@Test
	public void testValidation() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean( "property", "test@example.com" ) );
		assertNoViolations( violations );

		violations = validator.validate( new Bean( null, "invalid" ) );
		// @Email is declared on both the field and the getter, which are two violations (HV-2251)
		assertThat( violations ).containsOnlyViolations(
				violationOf( NotNull.class ).withProperty( "property" ),
				violationOf( Email.class ).withProperty( "email" ),
				violationOf( Email.class ).withProperty( "email" ) );

		violations = validator.forExecutables()
				.validateParameters( new Bean(), Bean.class.getMethod( "setEmail", String.class ),
						new Object[] { "invalid" } );
		assertThat( violations ).containsOnlyViolations(
				violationOf( Email.class )
						.withPropertyPath( pathWith().method( "setEmail" ).parameter( "email", 0 ) ) );

		violations = validator.forExecutables()
				.validateReturnValue( new Bean(), Bean.class.getMethod( "getEmail" ), "invalid" );
		assertThat( violations ).containsOnlyViolations(
				violationOf( Email.class )
						.withPropertyPath( pathWith().method( "getEmail" ).returnValue() ) );

		violations = validator.forExecutables()
				.validateConstructorParameters( Bean.class.getConstructor( String.class, String.class ),
						new Object[] { null, "invalid" } );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NotNull.class )
						.withPropertyPath( pathWith().constructor( Bean.class ).parameter( "property", 0 ) ),
				violationOf( Email.class )
						.withPropertyPath( pathWith().constructor( Bean.class ).parameter( "email", 1 ) ) );

		violations = validator.forExecutables()
				.validateConstructorReturnValue( Bean.class.getConstructor( String.class, String.class ),
						new Bean( null, "invalid" ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NotNull.class )
						.withPropertyPath( pathWith().constructor( Bean.class ).returnValue()
								.property( "property" ) ),
				violationOf( Email.class )
						.withPropertyPath( pathWith().constructor( Bean.class ).returnValue()
								.property( "email" ) ),
				violationOf( Email.class )
						.withPropertyPath( pathWith().constructor( Bean.class ).returnValue()
								.property( "email" ) ) );
	}

	@Test
	public void testValidationOnUnknownBean() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<UnknownBean>> violations = validator.validate( new UnknownBean() );
		assertNoViolations( violations );
	}

	@Test
	public void testValidationOnUnknownBeanMethodParameter() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<UnknownBean>> violations = validator.validate( new UnknownBean() );
		assertNoViolations( violations );

		violations = validator.forExecutables()
				.validateParameters( new UnknownBean(), UnknownBean.class.getMethod( "setMethod", String.class ),
						new Object[] { "" } );
		assertNoViolations( violations );
	}

	@Test
	public void testValidationOnUnknownBeanMethodReturnValue() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<UnknownBean>> violations = validator.forExecutables()
				.validateReturnValue( new UnknownBean(), UnknownBean.class.getMethod( "getMethod" ), "" );
		assertNoViolations( violations );
	}

	@Test
	public void testValidationOnUnknownBeanConstructorParameters() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<UnknownBean>> violations = validator.forExecutables()
				.validateConstructorParameters( UnknownBean.class.getConstructor( String.class ),
						new Object[] { "" } );
		assertNoViolations( violations );
	}

	@Test
	public void testValidationOnUnknownBeanConstructorReturnValue() throws NoSuchMethodException, SecurityException {
		Validator validator = getValidator();

		Set<ConstraintViolation<UnknownBean>> violations = validator.forExecutables()
				.validateConstructorReturnValue( UnknownBean.class.getConstructor( String.class ), new UnknownBean() );
		assertNoViolations( violations );
	}

	@Test
	public void testExistingInitializedLocale() {
		Locale defaultLocale = Locale.getDefault();

		try {
			Locale.setDefault( Locale.FRANCE );

			Validator validator = getValidatorWithInitializedLocale( Locale.FRANCE );

			Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean( "", "invalid" ) );
			assertThat( violations ).containsOnlyViolations(
					violationOf( Email.class ).withProperty( "email" ).withMessage( "doit être une adresse électronique syntaxiquement correcte" ),
					violationOf( Email.class ).withProperty( "email" ).withMessage( "doit être une adresse électronique syntaxiquement correcte" ) );
		}
		finally {
			Locale.setDefault( defaultLocale );
		}
	}

	@Test
	public void testUnavailableInitializedLocale() {
		Locale defaultLocale = Locale.getDefault();

		try {
			Locale georgianLocale = Locale.forLanguageTag( "ka-GE" );

			Locale.setDefault( georgianLocale );

			Validator validator = getValidatorWithInitializedLocale( georgianLocale );

			Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean( "", "invalid" ) );
			assertThat( violations ).containsOnlyViolations(
					violationOf( Email.class ).withProperty( "email" ).withMessage( "must be a well-formed email address" ),
					violationOf( Email.class ).withProperty( "email" ).withMessage( "must be a well-formed email address" ) );
		}
		finally {
			Locale.setDefault( defaultLocale );
		}
	}

	@TestForIssue(jiraKey = "HV-1681")
	@Test
	public void testValidOnUnknownBean() {
		Set<ConstraintViolation<AnotherBean>> violations = getValidator().validate( new AnotherBean() );
		assertNoViolations( violations );
	}

	@Test
	public void testUninitializedLocale() {
		assertThatThrownBy( () -> {
			Locale defaultLocale = Locale.getDefault();

			try {
				Locale.setDefault( Locale.FRANCE );

				ValidatorFactory validatorFactory = getValidatorFactoryWithInitializedLocale( Locale.ENGLISH );

				Validator validator = validatorFactory
						.usingContext()
						.messageInterpolator( new MessageInterpolator() {

							@Override
							public String interpolate(String messageTemplate, Context context, Locale locale) {
								return validatorFactory.getMessageInterpolator().interpolate( messageTemplate, context, locale );
							}

							@Override
							public String interpolate(String messageTemplate, Context context) {
								return validatorFactory.getMessageInterpolator().interpolate( messageTemplate, context, Locale.GERMAN );
							}
						} ).getValidator();

				Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean( "", "invalid" ) );
				assertThat( violations ).containsOnlyViolations(
						violationOf( Email.class ).withProperty( "email" ).withMessage( "doit être une adresse électronique syntaxiquement correcte" ) );
			}
			finally {
				Locale.setDefault( defaultLocale );
			}
		} ).isInstanceOf( ValidationException.class )
				.hasMessageMatching( "HV000250:.*" );
	}

	@Test
	public void testBeanMetaDataClassNormalizerNoNormalizer() {
		// In this case, as we haven't registered any metadata for the hierarchy, even if we have constraints,
		// we won't have any violations.
		Set<ConstraintViolation<Bean>> violations = getValidator().validate( new BeanProxy() );
		assertNoViolations( violations );

		// Now let's register the metadata for Bean and see how it goes
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );

		ValidatorFactory validatorFactory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.locales( Collections.singleton( Locale.getDefault() ) )
				.buildValidatorFactory();

		// As we don't have any metadata for BeanProxy, we consider it is not constrained at all.
		violations = validatorFactory.getValidator().validate( new BeanProxy() );
		assertNoViolations( violations );
	}

	@Test
	public void testBeanMetaDataClassNormalizer() {
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );

		var normalizer = new MyProxyInterfaceBeanMetaDataClassNormalizer();
		Class<?> target = normalizer.normalize( NestedBeanProxy.class );
		assertSame( Bean.class, target );
		assertSame( target, normalizer.normalize( target ) );

		ValidatorFactory validatorFactory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( new HashSet<>( Arrays.asList( Email.class.getName(), NotNull.class.getName() ) ) )
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.locales( Collections.singleton( Locale.getDefault() ) )
				.beanMetaDataClassNormalizer( normalizer )
				.buildValidatorFactory();

		Validator validator = validatorFactory.getValidator();

		Set<ConstraintViolation<Bean>> violations = validator.validate( new BeanProxy() );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NotNull.class ).withProperty( "property" ) );
		violations = validator.validate( new NestedBeanProxy() );
		assertThat( violations ).containsOnlyViolations(
				violationOf( NotNull.class ).withProperty( "property" ) );
	}

	@Test
	public void validatorSpecificTraversableResolver() {
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );
		beanMetaDataToInitialize.add( AnotherBean.class );
		beanMetaDataToInitialize.add( SomeEnum.class );

		ValidatorFactory validatorFactory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( new HashSet<>( Arrays.asList( Email.class.getName(), NotNull.class.getName() ) ) )
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.buildValidatorFactory();

		assertThatThrownBy( () -> {
			Validator validator = validatorFactory.usingContext().traversableResolver( new ThrowExceptionTraversableResolver() )
					.getValidator();
			validator.validate( new Bean() );
		} ).isInstanceOf( ValidationException.class )
				.hasCauseExactlyInstanceOf( ValidatorSpecificTraversableResolverUsedException.class );
	}

	@Test
	public void variousObjectTypes() {
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );
		beanMetaDataToInitialize.add( AnotherBean.class );
		beanMetaDataToInitialize.add( SomeEnum.class );
		beanMetaDataToInitialize.add( Values.Itr.class );

		ValidatorFactory validatorFactory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( new HashSet<>( Arrays.asList( Email.class.getName(), NotNull.class.getName() ) ) )
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.buildValidatorFactory();

		Validator validator = validatorFactory.getValidator();
		validator.validate( new Bean() );
	}

	@Test
	public void customizingMessageInterpolator() {
		ValidatorFactory validatorFactory = getValidatorFactory();

		Validator validator = validatorFactory.getValidator();
		Set<ConstraintViolation<Bean>> violations = validator.validate( new Bean( null, null ) );
		assertThat( violations ).containsOnlyViolations( violationOf( NotNull.class ).withMessage( "must not be null" ) );

		validator = validatorFactory.usingContext()
				.messageInterpolator( new MessageInterpolator() {

					@Override
					public String interpolate(String messageTemplate, Context context, Locale locale) {
						return "another string";
					}

					@Override
					public String interpolate(String messageTemplate, Context context) {
						return "another string";
					}
				} ).getValidator();

		violations = validator.validate( new Bean( null, null ) );
		assertThat( violations ).containsOnlyViolations( violationOf( NotNull.class ).withMessage( "another string" ) );
	}

	@Test
	public void testXmlDefinedConstraintsDiscoveryDisabled() {
		// we assume that all the metadata is defined in the xml,
		// hence there is no built-in constraints nor beans to init,
		// But we also do not ask HV to append the sets with the beans from XMLs or built-in constraints:
		try (
				ValidatorFactory factory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
						.configure()
						.builtinConstraints( Collections.emptySet() )
						.initializeBeanMetaData( Collections.emptySet() )
						.includeBeansAndConstraintsDefinedOnlyInXml( false )
						.addMapping( PredefinedScopeValidatorFactoryTest.class.getResourceAsStream( "constraints-simplexmlbean.xml" ) )
						.buildValidatorFactory()
		) {
			Validator validator = factory.getValidator();
			// Because all the metadata for this bean was in the XML, and we ignore it:
			assertNoViolations( validator.validate( new SimpleXmlBean() ) );
		}
	}

	@Test
	public void testXmlDefinedConstraintsDiscoveryEnabled() {
		// we assume that all the metadata is defined in the xml,
		// hence there is no built-in constraints nor beans to init:
		try (
				ValidatorFactory factory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
						.configure()
						.builtinConstraints( Collections.emptySet() )
						.initializeBeanMetaData( Collections.emptySet() )
						.addMapping( PredefinedScopeValidatorFactoryTest.class.getResourceAsStream( "constraints-simplexmlbean.xml" ) )
						.buildValidatorFactory()
		) {
			Validator validator = factory.getValidator();

			assertThat( validator.validate( new SimpleXmlBean() ) )
					.containsOnlyViolations(
							violationOf( Positive.class ).withMessage( "must be greater than 0" ),
							violationOf( NotNull.class ).withMessage( "must not be null" )
					);
		}
	}

	@Test
	public void testProgrammaticallyDefinedBeansDiscovery() {
		PredefinedScopeHibernateValidatorConfiguration configuration = Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( Set.of( Positive.class.getName(), NotNull.class.getName(), Email.class.getName() ) )
				.initializeBeanMetaData( Set.of( Bean.class ) )
				.includeBeansAndConstraintsDefinedOnlyInXml( false );
		ConstraintMapping mapping = configuration.createConstraintMapping();
		mapping.type( ProgrammaticBean.class ).field( "value" ).constraint( new PositiveDef() );
		configuration.addMapping( mapping );

		try ( ValidatorFactory factory = configuration.buildValidatorFactory() ) {
			Validator validator = factory.getValidator();
			assertThat( validator.validate( new ProgrammaticBean() ) ).containsOnlyViolations(
					violationOf( Positive.class ).withProperty( "value" )
			);
			assertThat( validator.validate( new Bean() ) ).containsOnlyViolations(
					violationOf( NotNull.class ).withProperty( "property" )
			);
		}
	}

	@Test
	public void testContributorDefinedBeansDiscovery() {
		try (
				ValidatorFactory factory = Validation.byProvider( PredefinedScopeHibernateValidator.class )
						.configure()
						.builtinConstraints( Set.of( Positive.class.getName() ) )
						.initializeBeanMetaData( Collections.emptySet() )
						.addProperty( BaseHibernateValidatorConfiguration.CONSTRAINT_MAPPING_CONTRIBUTORS, ProgrammaticMappingContributor.class.getName() )
						.buildValidatorFactory()
		) {
			assertThat( factory.getValidator().validate( new ProgrammaticBean() ) ).containsOnlyViolations(
					violationOf( Positive.class ).withProperty( "value" )
			);
		}
	}

	public static class ProgrammaticMappingContributor implements ConstraintMappingContributor {
		@Override
		public void createConstraintMappings(ConstraintMappingBuilder builder) {
			builder.addConstraintMapping().type( ProgrammaticBean.class ).field( "value" ).constraint( new PositiveDef() );
		}
	}

	private static class ProgrammaticBean {
		private int value;
	}

	private static ValidatorFactory getValidatorFactory() {
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );
		beanMetaDataToInitialize.add( AnotherBean.class );

		return Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( new HashSet<>( Arrays.asList( Email.class.getName(), NotNull.class.getName() ) ) )
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.buildValidatorFactory();
	}

	private static Validator getValidator() {
		return getValidatorFactory().getValidator();
	}

	private static ValidatorFactory getValidatorFactoryWithInitializedLocale(Locale locale) {
		Set<Class<?>> beanMetaDataToInitialize = new HashSet<>();
		beanMetaDataToInitialize.add( Bean.class );

		return Validation.byProvider( PredefinedScopeHibernateValidator.class )
				.configure()
				.builtinConstraints( new HashSet<>( Arrays.asList( Email.class.getName(), NotNull.class.getName() ) ) )
				.initializeBeanMetaData( beanMetaDataToInitialize )
				.locales( Collections.singleton( locale ) )
				.buildValidatorFactory();
	}

	private static Validator getValidatorWithInitializedLocale(Locale locale) {
		return getValidatorFactoryWithInitializedLocale( locale ).getValidator();
	}

	private enum SomeEnum {
		VALUE;
	}

	final class Values extends AbstractCollection<String> implements Collection<String> {
		public Iterator<String> iterator() {
			return new Itr( null );
		}

		public int size() {
			return 0;
		}

		public boolean isEmpty() {
			return true;
		}

		final class Itr implements Iterator<String> {
			private final Iterator<String> iterator;

			Itr(final Iterator<String> iterator) {
				this.iterator = iterator;
			}

			public boolean hasNext() {
				return iterator.hasNext();
			}

			public String next() {
				return "";
			}
		}
	}

	private static class Bean {

		@NotNull
		private String property;

		@Email
		private String email;

		public Bean() {
		}

		@Valid
		public Bean(@NotNull String property, @Email String email) {
			this.property = property;
			this.email = email;
		}

		@SuppressWarnings("unused")
		public String getProperty() {
			return property;
		}

		public @Email String getEmail() {
			return email;
		}

		@SuppressWarnings("unused")
		public void setEmail(@Email String email) {
			this.email = email;
		}
	}

	private static class AnotherBean {

		@Valid
		private final UnknownBean bean;


		private AnotherBean() {
			bean = new UnknownBean();
		}
	}

	private static class UnknownBean {

		public UnknownBean() {
		}

		@SuppressWarnings("unused")
		public UnknownBean(String parameter) {
		}

		@SuppressWarnings("unused")
		public String getMethod() {
			return null;
		}

		@SuppressWarnings("unused")
		public void setMethod(String parameter) {
		}
	}

	private interface MyProxyInterface {
	}

	private static class MyProxyInterfaceBeanMetaDataClassNormalizer implements BeanMetaDataClassNormalizer {

		@Override
		public <T> Class<? super T> normalize(Class<T> beanClass) {
			Class<? super T> target = beanClass;
			while ( !target.isInterface() && MyProxyInterface.class.isAssignableFrom( target ) ) {
				target = target.getSuperclass();
			}
			return target;
		}
	}

	private static class BeanProxy extends Bean implements MyProxyInterface {
	}

	private static class NestedBeanProxy extends BeanProxy {
	}

	private static class ThrowExceptionTraversableResolver implements TraversableResolver {

		@Override
		public boolean isReachable(Object traversableObject, Node traversableProperty, Class<?> rootBeanType, Path pathToTraversableObject,
				ElementType elementType) {
			throw new ValidatorSpecificTraversableResolverUsedException();
		}

		@Override
		public boolean isCascadable(Object traversableObject, Node traversableProperty, Class<?> rootBeanType, Path pathToTraversableObject,
				ElementType elementType) {
			throw new ValidatorSpecificTraversableResolverUsedException();
		}
	}

	private static class ValidatorSpecificTraversableResolverUsedException extends RuntimeException {
	}
}
