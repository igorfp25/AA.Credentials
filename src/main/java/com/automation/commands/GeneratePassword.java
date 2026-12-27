package com.automation.commands;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

import static com.automationanywhere.commandsdk.model.DataType.BOOLEAN;

import com.automationanywhere.botcommand.data.impl.CredentialObject;
import com.automationanywhere.botcommand.exception.BotCommandException;
import com.automationanywhere.commandsdk.annotations.BotCommand;
import com.automationanywhere.commandsdk.annotations.CommandPkg;
import com.automationanywhere.commandsdk.annotations.Execute;
import com.automationanywhere.commandsdk.annotations.Idx;
import com.automationanywhere.commandsdk.annotations.Inject;
import com.automationanywhere.commandsdk.annotations.Pkg;
import com.automationanywhere.commandsdk.annotations.rules.NotEmpty;
import com.automationanywhere.commandsdk.model.DataType;
import com.automationanywhere.commandsdk.model.AttributeType;
import com.automationanywhere.core.security.SecureString;


/**
 * Generates a secure random password and returns it as a Credential variable.
 *
 * The generated password guarantees that at least one character from each
 * enabled category is included in the final password.
 */
@BotCommand
@CommandPkg(
        name = "GeneratePassword",
        label = "Generate Random Password",
        node_label = "generate a secure random password {{length}} characters long",
        description = "Generates a secure random password",
        return_required = true,
        return_label = "Random password",
        return_name = "randomPassword",
        return_type = DataType.CREDENTIAL,
        documentation_url = "",
        icon = "VaultIcon.png"
        
)
public class GeneratePassword {

    /**
     * Character sets used during password generation.
     */
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final String DEFAULT_SPECIAL =
            "!@#$%^&*()_-+=<>?/{}[]|~";

    /**
     * Accepted password length. The minimum leaves room for one character of each type.
     */
    private static final int MIN_LENGTH = 4;
    private static final int MAX_LENGTH = 1024;

    /**
     * Cryptographically secure random generator.
     */
    private static final SecureRandom RANDOM = new SecureRandom();

    @Execute
    public CredentialObject generatePassword(

            @Idx(index = "1", type = AttributeType.NUMBER)
            @Pkg(label = "Password Length", description = "A whole number from " + MIN_LENGTH + " to " + MAX_LENGTH) @NotEmpty
            @Inject
            Double length,

            @Idx(index = "2", type = AttributeType.BOOLEAN)
            @Pkg(label = "Use Lowercase Letters (a-z)", description = "The password must contain lowercase letters",
                default_value = "true", default_value_type = BOOLEAN
            ) @NotEmpty
            @Inject
            Boolean useLowercase,

            @Idx(index = "3", type = AttributeType.BOOLEAN)
            @Pkg(label = "Use Uppercase Letters (A-Z)", description = "The password must contain uppercase letters",
                default_value = "true", default_value_type = BOOLEAN
            ) @NotEmpty
            Boolean useUppercase,

            @Idx(index = "4", type = AttributeType.BOOLEAN)
            @Pkg(label = "Use Numbers (0-9)", description = "The password must contain numbers",
                default_value = "true", default_value_type = BOOLEAN
            ) @NotEmpty
            Boolean useNumbers,

            @Idx(index = "5", type = AttributeType.BOOLEAN)
            @Pkg(label = "Use Special Characters", description = "The password must contain special characters",
                default_value = "true", default_value_type = BOOLEAN
            ) @NotEmpty
            Boolean useSpecialCharacters,

            @Idx(index = "6", type = AttributeType.TEXT)
            @Pkg(label = "Special Characters", description = "(OPTIONAL) Enter the allowed keyboard symbols, without spaces or separators. "
                + "Letters, numbers and emojis are not accepted. Type $$ for a dollar sign. "
                + "If blank, default special characters will be used. Default = " + DEFAULT_SPECIAL)
            String specialCharacters
    ) {

        int passwordLength = toPasswordLength(length);

        // Collect the character set of each enabled type.
        List<String> enabledSets = new ArrayList<>();

        if (useLowercase) {
            enabledSets.add(LOWERCASE);
        }

        if (useUppercase) {
            enabledSets.add(UPPERCASE);
        }

        if (useNumbers) {
            enabledSets.add(NUMBERS);
        }

        if (useSpecialCharacters) {
            enabledSets.add(toSpecialCharacterSet(specialCharacters));
        }

        // Ensure at least one character type is enabled.
        if (enabledSets.isEmpty()) {
            throw new BotCommandException("At least one character type must be selected.");
        }

        String characterPool = String.join("", enabledSets); // Combined character pool used for random generation.

        // Every accepted character is ASCII, so each one is a single byte.
        // A byte array is used because, unlike a String, it can be wiped.
        byte[] password = new byte[passwordLength];

        // Start with one mandatory character per enabled type, then fill from the combined pool.
        for (int i = 0; i < passwordLength; i++) {
            String source = i < enabledSets.size() ? enabledSets.get(i) : characterPool;
            password[i] = (byte) source.charAt(RANDOM.nextInt(source.length()));
        }

        /*
         * Shuffle password using Fisher-Yates shuffle algorithm
         * to avoid predictable character positions.
         */
        for (int i = passwordLength - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            byte temp = password[i];
            password[i] = password[j];
            password[j] = temp;
        }

        // SecureString copies the array and then wipes it.
        return new CredentialObject(new SecureString(password));
    }

    /**
     * Converts the length entered by the user, rejecting fractions and values out of range.
     * Calculated values such as 0.57 * 100 can be off by a tiny fraction, which is accepted.
     */
    private static int toPasswordLength(Double length) {
        long rounded = Math.round(length);

        if (Math.abs(length - rounded) > 1e-6 || rounded < MIN_LENGTH || rounded > MAX_LENGTH) {
            throw new BotCommandException(
                    "Password length must be a whole number from " + MIN_LENGTH + " to " + MAX_LENGTH + ".");
        }

        return (int) rounded;
    }

    /**
     * Returns the symbols entered by the user, or the default ones if the field is blank.
     * \p{Punct} matches only the 32 ASCII keyboard symbols, so emojis are rejected too.
     */
    private static String toSpecialCharacterSet(String specialCharacters) {
        if (specialCharacters == null || specialCharacters.isBlank()) {
            return DEFAULT_SPECIAL;
        }

        if (!specialCharacters.matches("\\p{Punct}+")) {
            throw new BotCommandException("Special Characters can contain only keyboard symbols such as !@#%. "
                    + "Letters, numbers, spaces, line breaks and emojis are not accepted.");
        }

        return specialCharacters;
    }
}
