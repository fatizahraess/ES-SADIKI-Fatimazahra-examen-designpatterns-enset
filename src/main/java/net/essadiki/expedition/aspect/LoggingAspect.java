package net.essadiki.expedition.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

@Aspect
@DeclarePrecedence("LoggingAspect, SecurityAspect, *")
public class LoggingAspect {

    @Around(
            "execution(* net.essadiki.expedition.model..*(..)) || " +
                    "execution(* net.essadiki.expedition.strategy..*(..)) || " +
                    "execution(* net.essadiki.expedition.adapter..*(..)) || " +
                    "execution(* net.essadiki.expedition.decorator..*(..)) || " +
                    "execution(* net.essadiki.expedition.state..*(..)) || " +
                    "execution(* net.essadiki.expedition.observer..*(..))"
    )
    public Object journaliser(ProceedingJoinPoint jp)
            throws Throwable {

        String methode = jp.getSignature().toShortString();

        System.out.println("[LOG] Appel : " + methode);

        try {
            Object resultat = jp.proceed();

            System.out.println(
                    "[LOG] Succes : " + methode
            );

            return resultat;

        } catch (Throwable e) {

            System.out.println(
                    "[LOG] Exception : " + methode
                            + " - " + e.getMessage()
            );

            throw e;
        }
    }
}