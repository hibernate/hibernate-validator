package org.hibernate.validator.performance.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.PredefinedScopeHibernateValidator;
import org.hibernate.validator.performance.cascaded.CascadedValidation;
import org.hibernate.validator.performance.cascaded.CascadedWithLotsOfItemsAndCyclesValidation;
import org.hibernate.validator.performance.cascaded.CascadedWithLotsOfItemsAndMoreConstraintsValidation;
import org.hibernate.validator.performance.cascaded.CascadedWithLotsOfItemsValidation;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Fork(1)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class FactoryMetadataBootstrap {
	private static final List<Class<?>> TYPES = List.of(
			CascadedValidation.Person.class,
			CascadedWithLotsOfItemsValidation.Shop.class, CascadedWithLotsOfItemsValidation.Article.class,
			CascadedWithLotsOfItemsAndMoreConstraintsValidation.Shop.class, CascadedWithLotsOfItemsAndMoreConstraintsValidation.Article.class,
			CascadedWithLotsOfItemsAndCyclesValidation.Shop.class, CascadedWithLotsOfItemsAndCyclesValidation.Article.class
	);
	private static final Set<Class<?>> REGISTERED_TYPES = Set.copyOf( TYPES );
	private static final Set<String> BUILTIN_CONSTRAINTS = Set.of( NotNull.class.getName(), Size.class.getName() );

	@Setup
	public void verifyModel() {
		assertThat( regularScope() ).isEqualTo( TYPES.size() );
		assertThat( predefinedScope() ).isEqualTo( TYPES.size() );
	}

	@Benchmark
	public int regularScope() {
		try ( ValidatorFactory factory = Validation.byProvider( HibernateValidator.class ).configure()
				.ignoreXmlConfiguration().buildValidatorFactory() ) {
			return readMetadata( factory );
		}
	}

	@Benchmark
	public int predefinedScope() {
		try ( ValidatorFactory factory = Validation.byProvider( PredefinedScopeHibernateValidator.class ).configure()
				.ignoreXmlConfiguration().builtinConstraints( BUILTIN_CONSTRAINTS )
				.initializeBeanMetaData( REGISTERED_TYPES ).buildValidatorFactory() ) {
			return readMetadata( factory );
		}
	}

	private static int readMetadata(ValidatorFactory factory) {
		Validator validator = factory.getValidator();
		int constrainedTypes = 0;
		for ( Class<?> type : TYPES ) {
			if ( validator.getConstraintsForClass( type ).isBeanConstrained() ) {
				constrainedTypes++;
			}
		}
		return constrainedTypes;
	}
}
