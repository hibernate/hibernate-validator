package org.hibernate.validator.performance.cascaded;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.GroupSequence;
import jakarta.validation.Valid;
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
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.SECONDS)
@Fork(1)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
public class CascadedGroupValidation {
	private interface First {}

	private interface Second {}

	private interface Third {}

	@GroupSequence({ Second.class, Third.class })
	private interface Ordered {}

	private static final Class<?>[] ORDINARY = { First.class, Second.class, Third.class };
	private static final Class<?>[] SEQUENCED = { First.class, Ordered.class };

	@Param({ "3", "2000" })
	public int size;

	@Param({ "false", "true" })
	public boolean sharedConstraint;

	private ValidatorFactory factory;
	private Validator validator;
	private Catalog catalog;

	@Setup
	public void setup() {
		List<Article> articles = new ArrayList<>( size );
		for ( int i = 0; i < size; i++ ) {
			articles.add( sharedConstraint ? new SharedArticle() : new DisjointArticle() );
		}
		catalog = new Catalog( articles );
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
		// All three groups succeed, so the sequence must reach its final step.
		assertThat( validator.validate( catalog, ORDINARY ) ).isEmpty();
		assertThat( validator.validate( catalog, SEQUENCED ) ).isEmpty();
	}

	@TearDown
	public void close() {
		factory.close();
	}

	@Benchmark
	public Set<ConstraintViolation<Catalog>> ordinaryGroups() {
		return validator.validate( catalog, ORDINARY );
	}

	@Benchmark
	public Set<ConstraintViolation<Catalog>> groupSequence() {
		return validator.validate( catalog, SEQUENCED );
	}

	public static class Catalog {
		private final List<@Valid Article> articles;

		Catalog(List<Article> articles) {
			this.articles = articles;
		}
	}

	private abstract static class Article {
		@Size(min = 1, groups = First.class)
		private String sku = "sku";

		@Size(min = 1, groups = Second.class)
		private String description = "description";

		@Size(min = 1, groups = Third.class)
		private String note = "note";
	}

	private static class SharedArticle extends Article {
		@NotNull(groups = { First.class, Second.class })
		private String name = "name";
	}

	private static class DisjointArticle extends Article {
		@NotNull(groups = First.class)
		private String name = "name";
	}
}
