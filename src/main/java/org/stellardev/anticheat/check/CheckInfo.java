package org.stellardev.anticheat.check;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CheckInfo {
    CheckType type();

    String subType();

    double buffer() default 0.0;

    PunishType punishType() default PunishType.BAN;

    CheckState state() default CheckState.RELEASE;

    int maxVl() default -1;

    boolean punish() default true;

    boolean enabled() default true;
}
