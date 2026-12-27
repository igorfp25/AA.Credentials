package commands;

import com.automation.commands.GeneratePassword;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.automationanywhere.botcommand.data.impl.CredentialObject;
import com.automationanywhere.botcommand.exception.BotCommandException;

public class Test_GeneratePassword {

    private static final String LENGTH_MESSAGE = "Password length must be a whole number from 4 to 1024\\.";
    private static final String SYMBOLS_MESSAGE = "Special Characters can contain only keyboard symbols .*";

    // The symbols used when the Special Characters field is blank.
    private static final String DEFAULT_SYMBOLS = "[!@#$%^&*()_\\-+=<>?/{}\\[\\]|~]";

    private GeneratePassword command;

    @BeforeClass
    public void setup() {
        command = new GeneratePassword();
    }

    @Test
    public void shouldGeneratePasswordWithCorrectLength() {

        CredentialObject result = command.generatePassword(
                12.0,
                true,
                true,
                true,
                true,
                "!@#$%"
        );

        String password = result.get().getInsecureString();

        Assert.assertNotNull(password);
        Assert.assertEquals(password.length(), 12);
    }

    @Test
    public void shouldGenerateLowercaseOnlyPassword() {

        CredentialObject result = command.generatePassword(
                10.0,
                true,
                false,
                false,
                false,
                ""
        );

        String password = result.get().getInsecureString();

        Assert.assertTrue(password.matches("[a-z]{10}"));
    }

    @Test
    public void shouldGenerateUppercaseOnlyPassword() {

        CredentialObject result = command.generatePassword(
                10.0,
                false,
                true,
                false,
                false,
                ""
        );

        String password = result.get().getInsecureString();

        Assert.assertTrue(password.matches("[A-Z]{10}"));
    }

    @Test
    public void shouldGenerateNumbersOnlyPassword() {

        CredentialObject result = command.generatePassword(
                8.0,
                false,
                false,
                true,
                false,
                ""
        );

        String password = result.get().getInsecureString();

        Assert.assertTrue(password.matches("[0-9]{8}"));
    }

    @Test
    public void shouldGenerateSpecialCharactersOnlyPassword() {

        CredentialObject result = command.generatePassword(
                10.0,
                false,
                false,
                false,
                true,
                "@#"
        );

        String password = result.get().getInsecureString();

        Assert.assertTrue(password.matches("[@#]{10}"));
    }

    @Test
    public void shouldGeneratePasswordWithAllowedCharactersOnly() {

        CredentialObject result = command.generatePassword(
                20.0,
                true,
                true,
                true,
                true,
                "@#"
        );

        String password = result.get().getInsecureString();

        Assert.assertNotNull(password);
        Assert.assertEquals(password.length(), 20);

        Assert.assertTrue(
                password.matches("[a-zA-Z0-9@#]+"));
    }

    @DataProvider
    public Object[][] invalidLengths() {
        return new Object[][] {
                {-1.0}, {0.0}, {3.0}, {12.9}, {1025.0}, {3000000000.0},
                {Double.NaN}, {Double.POSITIVE_INFINITY}
        };
    }

    @Test(dataProvider = "invalidLengths",
            expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = LENGTH_MESSAGE)
    public void shouldRejectInvalidLength(double length) {

        command.generatePassword(
                length,
                true,
                true,
                true,
                true,
                "!@#"
        );
    }

    @DataProvider
    public Object[][] validLengths() {
        return new Object[][] {
                {4.0, 4},
                {1024.0, 1024},
                {0.57 * 100, 57} // 56.99999999999999 because of floating point rounding
        };
    }

    @Test(dataProvider = "validLengths")
    public void shouldAcceptValidLength(double length, int expectedLength) {

        Assert.assertEquals(generate(length, true, "!@#").length(), expectedLength);
    }

    @Test(expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = "At least one character type must be selected\\.")
    public void shouldThrowExceptionWhenNoCharacterTypeSelected() {

        command.generatePassword(
                10.0,
                false,
                false,
                false,
                false,
                ""
        );
    }

    @DataProvider
    public Object[][] blankSpecialCharacters() {
        return new Object[][] { {null}, {""}, {" "}, {"\t"}, {"\r\n"} };
    }

    @Test(dataProvider = "blankSpecialCharacters")
    public void shouldUseDefaultSpecialCharactersWhenBlank(String specialCharacters) {

        String password = generate(15.0, false, specialCharacters);

        Assert.assertTrue(password.matches(DEFAULT_SYMBOLS + "{15}"), password);
    }

    @DataProvider
    public Object[][] invalidSpecialCharacters() {
        return new Object[][] {
                {"abc"}, {"123"}, {"!a"},
                {"! @"}, {"!, @, #"}, {"!@#\r\n"}, {"!\t"},
                {"\u00A3"},        // pound sign
                {"\u20AC"},        // euro sign
                {"\u201C"},        // curly quote
                {"\uD83D\uDE00"},  // smiley emoji
                {"\u2705"},        // check mark emoji
                {"\u2600"},        // sun emoji
                {"\u2764\uFE0F"},  // red heart emoji
                {"\u203C"},        // double exclamation emoji
                {"!@#\u2B50"}      // star emoji among valid symbols
        };
    }

    @Test(dataProvider = "invalidSpecialCharacters",
            expectedExceptions = BotCommandException.class,
            expectedExceptionsMessageRegExp = SYMBOLS_MESSAGE)
    public void shouldRejectAnythingButKeyboardSymbols(String specialCharacters) {

        generate(12.0, true, specialCharacters);
    }

    @Test
    public void shouldAcceptEveryKeyboardSymbol() {

        String symbols = "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~";
        Assert.assertEquals(symbols.length(), 32);

        String password = generate(1024.0, false, symbols);

        for (char c : password.toCharArray()) {
            Assert.assertTrue(symbols.indexOf(c) >= 0, "unexpected character: " + c);
        }
    }

    @Test
    public void shouldIncludeEveryEnabledTypeAndShuffle() {

        boolean shuffled = false;

        // 4 characters and 4 types: a correct password always has exactly one of each.
        for (int i = 0; i < 200; i++) {

            String password = generate(4.0, true, null);

            Assert.assertTrue(password.matches(
                    "(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*" + DEFAULT_SYMBOLS + ").{4}"), password);

            shuffled |= !password.matches("[a-z].*");
        }

        Assert.assertTrue(shuffled, "the lowercase letter always came first");
    }

    @Test
    public void shouldGenerateDifferentPasswords() {

        CredentialObject result1 = command.generatePassword(
                16.0,
                true,
                true,
                true,
                true,
                "!@#"
        );

        CredentialObject result2 = command.generatePassword(
                16.0,
                true,
                true,
                true,
                true,
                "!@#"
        );

        String password1 = result1.get().getInsecureString();
        String password2 = result2.get().getInsecureString();

        Assert.assertNotEquals(password1, password2);
    }

    /**
     * Generates a password with special characters, and with the other three types if requested.
     */
    private String generate(double length, boolean lettersAndNumbers, String specialCharacters) {

        return command.generatePassword(
                length,
                lettersAndNumbers,
                lettersAndNumbers,
                lettersAndNumbers,
                true,
                specialCharacters
        ).get().getInsecureString();
    }
}
