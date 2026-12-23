package org.hibernate.validator.test.cfg;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;
import static org.hibernate.validator.testutils.ValidatorUtil.getValidatingProxy;

import java.lang.annotation.Annotation;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.cfg.ConstraintDef;
import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.cfg.defs.LuhnCheckDef;
import org.hibernate.validator.cfg.defs.ParameterScriptAssertDef;
import org.hibernate.validator.cfg.defs.ar.CUILDef;
import org.hibernate.validator.cfg.defs.ar.CUITDef;
import org.hibernate.validator.cfg.defs.br.CNPJDef;
import org.hibernate.validator.cfg.defs.br.CPFDef;
import org.hibernate.validator.cfg.defs.br.NFeAccessKeyDef;
import org.hibernate.validator.cfg.defs.br.RENAVAMDef;
import org.hibernate.validator.cfg.defs.br.TituloEleitoralDef;
import org.hibernate.validator.cfg.defs.it.CodiceFiscaleDef;
import org.hibernate.validator.cfg.defs.it.PartitaIVADef;
import org.hibernate.validator.cfg.defs.kor.KorRRNDef;
import org.hibernate.validator.cfg.defs.pl.NIPDef;
import org.hibernate.validator.cfg.defs.pl.PESELDef;
import org.hibernate.validator.cfg.defs.pl.REGONDef;
import org.hibernate.validator.cfg.defs.py.RUCDef;
import org.hibernate.validator.cfg.defs.ru.INNDef;
import org.hibernate.validator.constraints.LuhnCheck;
import org.hibernate.validator.constraints.ar.CUIL;
import org.hibernate.validator.constraints.ar.CUIT;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.hibernate.validator.constraints.br.NFeAccessKey;
import org.hibernate.validator.constraints.br.RENAVAM;
import org.hibernate.validator.constraints.br.TituloEleitoral;
import org.hibernate.validator.constraints.it.CodiceFiscale;
import org.hibernate.validator.constraints.it.PartitaIVA;
import org.hibernate.validator.constraints.kor.KorRRN;
import org.hibernate.validator.constraints.pl.NIP;
import org.hibernate.validator.constraints.pl.PESEL;
import org.hibernate.validator.constraints.pl.REGON;
import org.hibernate.validator.constraints.py.RUC;
import org.hibernate.validator.constraints.ru.INN;
import org.hibernate.validator.testutil.PrefixableParameterNameProvider;

import org.junit.jupiter.api.Test;

/**
 * @author Marko Bekhta
 */
public class ProgrammaticConstraintDefinitionsTest {

	@Test
	public void countrySpecificProgrammaticDefinition() {
		doProgrammaticTest( CUIL.class, new CUILDef(), "20-12345678-6", "30-12345678-1", "invalid Argentine Unique Labor Identification Code (CUIL)" );
		doProgrammaticTest( CUIT.class, new CUITDef(), "30-12345678-1", "21-12345678-2", "invalid Argentine Unique Tax Identification Code (CUIT)" );

		doProgrammaticTest( RENAVAM.class, new RENAVAMDef(), "00616425929", "02163351641", "invalid Brazilian RENAVAM number" );
		doProgrammaticTest( TituloEleitoral.class, new TituloEleitoralDef(), "083578481406", "48255-77", "invalid Brazilian Voter ID card number" );
		doProgrammaticTest( CPF.class, new CPFDef(), "134.241.313-00", "48255-77", "invalid Brazilian individual taxpayer registry number (CPF)" );
		doProgrammaticTest( NFeAccessKey.class, new NFeAccessKeyDef(), "35261041348630000139550010000000011123456782", "35261041348630000139550010000000011123456783",
				"invalid Brazilian NF-e access key" );
		doProgrammaticTest( CNPJ.class, new CNPJDef(), "91.509.901/0001-69", "91.509.901/0001-60",
				"invalid Brazilian corporate taxpayer registry number (CNPJ)"
		);

		doProgrammaticTest( REGON.class, new REGONDef(), "49905531368510", "49905531368512", "invalid Polish Taxpayer Identification Number (REGON)" );
		doProgrammaticTest( REGON.class, new REGONDef(), "858336997", "691657185", "invalid Polish Taxpayer Identification Number (REGON)" );
		doProgrammaticTest( PESEL.class, new PESELDef(), "12252918020", "44051401358", "invalid Polish National Identification Number (PESEL)" );
		doProgrammaticTest( NIP.class, new NIPDef(), "1786052059", "2596048505", "invalid VAT Identification Number (NIP)" );

		doProgrammaticTest( RUC.class, new RUCDef(), "1234567A-2", "1234567A-3", "invalid Paraguayan Unique Taxpayer Registry number (RUC)" );

		doProgrammaticTest( INN.class, new INNDef().type( INN.Type.INDIVIDUAL ), "127530851622", "127530851623", "invalid Russian taxpayer identification number (INN)" );
		doProgrammaticTest( INN.class, new INNDef().type( INN.Type.JURIDICAL ), "8606995694", "8606995695", "invalid Russian taxpayer identification number (INN)" );

		doProgrammaticTest( CodiceFiscale.class, new CodiceFiscaleDef(), "RSSMRA80A01H501U", "RSSMRA80A01H501V", "invalid Italian tax code (codice fiscale)" );
		doProgrammaticTest( PartitaIVA.class, new PartitaIVADef(), "00743110157", "00743110158", "invalid Italian VAT number (partita IVA)" );

		doProgrammaticTest( KorRRN.class, new KorRRNDef().validateCheckDigit( KorRRN.ValidateCheckDigit.NEVER ), "030205-1000004", "010199-1063015",
				"invalid Korean resident registration number (KorRRN)" );
		doProgrammaticTest( KorRRN.class, new KorRRNDef().validateCheckDigit( KorRRN.ValidateCheckDigit.ALWAYS ), "030205-2567485", "030299-5000000",
				"invalid Korean resident registration number (KorRRN)" );
		doProgrammaticTest( KorRRN.class, new KorRRNDef(), "030205-1000004", "010199-1063015", "invalid Korean resident registration number (KorRRN)" );
	}

	@Test
	public void luhnCheckDefProgrammaticDefinition() {
		doProgrammaticTest( LuhnCheck.class, new LuhnCheckDef().startIndex( 0 )
				.endIndex( Integer.MAX_VALUE )
				.checkDigitIndex( -1 )
				.ignoreNonDigitCharacters( false ),
				"A79927398713", 1
		);
		doProgrammaticTest( LuhnCheck.class, new LuhnCheckDef().startIndex( 0 )
				.endIndex( Integer.MAX_VALUE )
				.checkDigitIndex( -1 )
				.ignoreNonDigitCharacters( true ),
				"A79927398713", 0
		);
	}

	@Test
	public void parameterScriptAssertDefProgrammaticDefinition() throws NoSuchMethodException {
		doExecutableProgrammaticTest( new ParameterScriptAssertDef().script( "param0.size() > 3" ).lang( "groovy" ), "asd", true );
		doExecutableProgrammaticTest( new ParameterScriptAssertDef().script( "param0.size() > 3" ).lang( "groovy" ), "asdqwe", false );
	}

	private void doExecutableProgrammaticTest(ParameterScriptAssertDef parameterScriptAssertDef, String content, boolean error)
			throws NoSuchMethodException {
		HibernateValidatorConfiguration config = Validation.byProvider( HibernateValidator.class ).configure();
		ConstraintMapping mapping = config.createConstraintMapping();
		mapping.type( Foo.class )
				.ignoreAllAnnotations()
				.method( "setSource", String.class )
				.crossParameter()
				.constraint( parameterScriptAssertDef );

		Validator validator = config.addMapping( mapping )
				.parameterNameProvider( new PrefixableParameterNameProvider( "param" ) )
				.buildValidatorFactory()
				.getValidator();

		Foo bar = getValidatingProxy(
				new Bar( "" ),
				validator
		);

		if ( error ) {
			assertThatThrownBy( () -> bar.setSource( content ) )
					.isInstanceOf( ConstraintViolationException.class );
		}
		else {
			bar.setSource( content );
		}
	}

	private void doProgrammaticTest(Class<? extends Annotation> constraint, ConstraintDef<?, ?> def, String content, int numOfViolations) {
		HibernateValidatorConfiguration config = Validation.byProvider( HibernateValidator.class ).configure();
		ConstraintMapping mapping = config.createConstraintMapping();
		mapping.type( Bar.class )
				.ignoreAllAnnotations()
				.field( "source" )
				.constraint( def );

		Validator validator = config.addMapping( mapping )
				.buildValidatorFactory()
				.getValidator();

		Set<ConstraintViolation<Bar>> violations = validator.validate( new Bar( content ) );
		if ( numOfViolations > 0 ) {
			assertThat( violations ).containsOnlyViolations(
					violationOf( constraint )
			);
		}
		else {
			assertNoViolations( violations );
		}
	}

	private void doProgrammaticTest(Class<? extends Annotation> constraint, ConstraintDef<?, ?> def, String validNum, String invalidNum, String message) {
		HibernateValidatorConfiguration config = Validation.byProvider( HibernateValidator.class ).configure();
		ConstraintMapping mapping = config.createConstraintMapping();
		mapping.type( OtherPerson.class )
				.ignoreAllAnnotations()
				.field( "number" )
				.constraint( def );

		Validator validator = config.addMapping( mapping )
				.buildValidatorFactory()
				.getValidator();

		Set<ConstraintViolation<OtherPerson>> violations = validator.validate( new OtherPerson( invalidNum ) );
		assertThat( violations ).containsOnlyViolations(
				violationOf( constraint ).withMessage( message )
		);
		assertNoViolations( validator.validate( new OtherPerson( validNum ) ) );
	}

	@SuppressWarnings("unused")
	private static class OtherPerson {

		private final String number;

		public OtherPerson(String number) {
			this.number = number;
		}

		public String getNumber() {
			return number;
		}

	}

	public interface Foo {

		String getSource();

		void setSource(String source);
	}

	private static class Bar implements Foo {

		private String source;

		public Bar(String source) {
			this.source = source;
		}

		@Override
		public String getSource() {
			return source;
		}

		@Override
		public void setSource(String source) {
			this.source = source;
		}
	}
}
