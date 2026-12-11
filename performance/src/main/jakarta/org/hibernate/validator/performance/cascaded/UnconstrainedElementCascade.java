package org.hibernate.validator.performance.cascaded;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;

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
public class UnconstrainedElementCascade {
	@Param({ "0", "10000" })
	public int size;

	private ValidatorFactory factory;
	private Validator validator;
	private Batch batch;

	@Setup
	public void setup() {
		List<Item> items = new ArrayList<>( size );
		for ( int i = 0; i < size; i++ ) {
			items.add( new Item() );
		}
		batch = new Batch( items );
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
		assertThat( validator.validate( batch ) ).isEmpty();
	}

	@TearDown
	public void close() {
		factory.close();
	}

	@Benchmark
	public Set<ConstraintViolation<Batch>> validate() {
		return validator.validate( batch );
	}

	public static class Batch {
		@NotNull
		private final List<@Valid Item> items;

		Batch(List<Item> items) {
			this.items = items;
		}
	}

	private static class Item {}
}
