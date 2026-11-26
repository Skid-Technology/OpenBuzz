package org.stellardev.anticheat.util.mc;

import com.google.common.cache.CacheLoader;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

class XMaterialRegexLoader extends CacheLoader<String, Pattern> {
    @Override
    public Pattern load(String regex) {
        try {
            return Pattern.compile(regex);
        } catch (PatternSyntaxException ex) {
            ex.printStackTrace();
            return null;
        }
    }
}
