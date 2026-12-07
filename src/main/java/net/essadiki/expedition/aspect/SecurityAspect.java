package net.essadiki.expedition.aspect;

import net.essadiki.expedition.security.Role;
import net.essadiki.expedition.security.SecurityContext;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

@Aspect
public class SecurityAspect {

    @Before(
            "execution(* net.essadiki.expedition.model.Expedition.expedier(..)) || " +
                    "execution(* net.essadiki.expedition.model.Expedition.confirmerLivraison(..)) || " +
                    "execution(* net.essadiki.expedition.model.Expedition.changerEtat(..))"
    )
    public void verifierAcces() {

        if (SecurityContext.getRole() != Role.AGENT) {

            throw new SecurityException(
                    "Acces refuse : role AGENT obligatoire"
            );
        }
    }
}