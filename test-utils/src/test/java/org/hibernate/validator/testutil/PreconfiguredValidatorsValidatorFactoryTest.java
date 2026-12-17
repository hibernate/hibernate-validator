
package org.hibernate.validator.testutil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.easymock.EasyMock.*;

import java.util.Map;

import jakarta.validation.ClockProvider;
import jakarta.validation.Configuration;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorFactory;
import jakarta.validation.MessageInterpolator;
import jakarta.validation.ParameterNameProvider;
import jakarta.validation.TraversableResolver;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorContext;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.easymock.Capture;

public class PreconfiguredValidatorsValidatorFactoryTest {

	private ValidatorFactory defaultValidationFactory;
	private ValidatorFactory delegated;
	private ConstraintValidatorFactory fallback;
	private TestConfiguration configuration;
	private Capture<ConstraintValidatorFactory> wrappedFactory;

	private interface TestConfiguration extends Configuration<TestConfiguration> {
	}

	@BeforeEach
	public void setUp() {
		defaultValidationFactory = createMock( ValidatorFactory.class );
		delegated = createMock( ValidatorFactory.class );
		fallback = createMock( ConstraintValidatorFactory.class );
		configuration = createMock( TestConfiguration.class );
		wrappedFactory = newCapture();
	}

	@Test
	public void testOverridesConfiguredValidator() {
		CountValidationCallsValidator validator = new CountValidationCallsValidator();

		PreconfiguredValidatorsValidatorFactory factory = build(
				Map.of( CountValidationCallsValidator.class, validator )
		);

		assertThat( wrappedFactory.getValue()
				.getInstance( CountValidationCallsValidator.class ) )
				.isSameAs( validator );

		verifyMocks();
	}

	@Test
	public void testFallsBackToConfiguredConstraintValidatorFactory() {
		CountValidationCallsValidator validator = new CountValidationCallsValidator();

		expect( fallback.getInstance( CountValidationCallsValidator.class ) )
				.andReturn( validator );

		PreconfiguredValidatorsValidatorFactory factory = build( Map.of() );

		assertThat( wrappedFactory.getValue()
				.getInstance( CountValidationCallsValidator.class ) )
				.isSameAs( validator );

		verifyMocks();
	}

	@Test
	public void testDelegatesValidatorFactoryMethods() {
		Validator validator = createMock( Validator.class );
		ValidatorContext context = createMock( ValidatorContext.class );
		MessageInterpolator interpolator = createMock( MessageInterpolator.class );
		TraversableResolver resolver = createMock( TraversableResolver.class );
		ConstraintValidatorFactory constraintValidatorFactory =
				createMock( ConstraintValidatorFactory.class );
		ParameterNameProvider parameterNameProvider =
				createMock( ParameterNameProvider.class );
		ClockProvider clockProvider = createMock( ClockProvider.class );

		expect( delegated.getValidator() ).andReturn( validator );
		expect( delegated.usingContext() ).andReturn( context );
		expect( delegated.getMessageInterpolator() ).andReturn( interpolator );
		expect( delegated.getTraversableResolver() ).andReturn( resolver );
		expect( delegated.getConstraintValidatorFactory() )
				.andReturn( constraintValidatorFactory );
		expect( delegated.getParameterNameProvider() )
				.andReturn( parameterNameProvider );
		expect( delegated.getClockProvider() ).andReturn( clockProvider );
		expect( delegated.unwrap( ValidatorFactory.class ) ).andReturn( delegated );

		PreconfiguredValidatorsValidatorFactory factory = build( Map.of() );

		assertThat( factory.getValidator() ).isSameAs( validator );
		assertThat( factory.usingContext() ).isSameAs( context );
		assertThat( factory.getMessageInterpolator() ).isSameAs( interpolator );
		assertThat( factory.getTraversableResolver() ).isSameAs( resolver );
		assertThat( factory.getConstraintValidatorFactory() )
				.isSameAs( constraintValidatorFactory );
		assertThat( factory.getParameterNameProvider() )
				.isSameAs( parameterNameProvider );
		assertThat( factory.getClockProvider() ).isSameAs( clockProvider );
		assertThat( factory.unwrap( ValidatorFactory.class ) ).isSameAs( delegated );

		verifyMocks();
	}

	@Test
	public void testClosesBothValidatorFactories() {
		delegated.close();
		defaultValidationFactory.close();

		PreconfiguredValidatorsValidatorFactory factory = build( Map.of() );

		factory.close();

		verifyMocks();
	}

	@Test
	public void testClosesDefaultFactoryWhenDelegatedCloseFails() {
		IllegalStateException failure = new IllegalStateException( "close failed" );

		delegated.close();
		expectLastCall().andThrow( failure );

		defaultValidationFactory.close();

		PreconfiguredValidatorsValidatorFactory factory = build( Map.of() );

		assertThatThrownBy( factory::close )
				.isSameAs( failure );

		verifyMocks();
	}

	private PreconfiguredValidatorsValidatorFactory build(
			Map<Class<? extends ConstraintValidator>, ConstraintValidator<?, ?>> validators) {

		expect( defaultValidationFactory.getConstraintValidatorFactory() )
				.andReturn( fallback );

		expect( configuration.constraintValidatorFactory( capture( wrappedFactory ) ) )
				.andReturn( configuration );

		expect( configuration.buildValidatorFactory() )
				.andReturn( delegated );

		replay( defaultValidationFactory, delegated, fallback, configuration );

		return PreconfiguredValidatorsValidatorFactory.builder()
				.defaultValidators( validators )
				.build( defaultValidationFactory, configuration );
	}

	private void verifyMocks() {
		verify( defaultValidationFactory, delegated, fallback, configuration );
	}
}
