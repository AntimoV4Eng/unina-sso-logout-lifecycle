package it.unina.sso.logout.configuration;

import aQute.bnd.annotation.metatype.Meta;

import com.liferay.portal.configuration.metatype.annotations.ExtendedObjectClassDefinition;

@ExtendedObjectClassDefinition(
    category = "security-tools",
    scope = ExtendedObjectClassDefinition.Scope.SYSTEM
)
@Meta.OCD(
    id = "it.unina.sso.logout.configuration.UninaSsoLogoutConfiguration",
    localization = "content/Language",
    name = "unina-sso-logout-configuration-name"
)
public interface UninaSsoLogoutConfiguration {

    @Meta.AD(
        deflt = "https://nsso.unina.it/flow/auth/logout",
        name = "Monokee logout URL",
        required = false
    )
    String monokeeLogoutUrl();

    @Meta.AD(
        deflt = "61c47517-ae0e-412b-a1a4-653f407b64b6",
        name = "Monokee domain ID",
        required = false
    )
    String domainId();

    @Meta.AD(
        deflt = "https://www.ssignon.unina.it/openam/UI/Logout",
        name = "OpenAM logout URL",
        required = false
    )
    String openAmLogoutUrl();

    @Meta.AD(deflt = "false", name = "Monokee dark mode", required = false)
    boolean darkMode();

    @Meta.AD(
        deflt =
            "www.agraria.intranet.unina.it|" +
            "www.diarc.intranet.unina.it|" +
            "www.dipartimentodibiologia.intranet.unina.it|" +
            "www.demi.intranet.unina.it|" +
            "www.farmacia.intranet.unina.it|" +
            "www.fisica.intranet.unina.it|" +
            "www.giurisprudenza.intranet.unina.it|" +
            "www.dicmapi.intranet.unina.it|" +
            "www.dicea.intranet.unina.it|" +
            "www.dieti.intranet.unina.it|" +
            "www.dii.intranet.unina.it|" +
            "www.matematica.intranet.unina.it|" +
            "www.dmcc.intranet.unina.it|" +
            "www.mmbm.intranet.unina.it|" +
            "www.mvpa.intranet.unina.it|" +
            "www.neuroscienze.intranet.unina.it|" +
            "www.sanitapubblica.intranet.unina.it|" +
            "www.scienzebiomedicheavanzate.intranet.unina.it|" +
            "www.scienzechimiche.intranet.unina.it|" +
            "www.distar.intranet.unina.it|" +
            "www.dises.intranet.unina.it|" +
            "www.medicinatraslazionale.intranet.unina.it|" +
            "www.scienzepolitiche.intranet.unina.it|" +
            "www.scienzesociali.intranet.unina.it|" +
            "www.dist.intranet.unina.it|" +
            "www.studiumanistici.intranet.unina.it",
        name = "Allowed virtual hosts",
        required = false
    )
    String[] allowedHosts();
}
