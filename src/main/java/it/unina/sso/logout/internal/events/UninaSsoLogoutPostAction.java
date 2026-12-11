package it.unina.sso.logout.internal.events;

import com.liferay.portal.configuration.metatype.bnd.util.ConfigurableUtil;
import com.liferay.portal.kernel.events.ActionException;
import com.liferay.portal.kernel.events.LifecycleAction;
import com.liferay.portal.kernel.events.LifecycleEvent;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.URLCodec;

import it.unina.sso.logout.configuration.UninaSsoLogoutConfiguration;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;

@Component(
    configurationPid = "it.unina.sso.logout.configuration.UninaSsoLogoutConfiguration",
    immediate = true,
    property = {
        "key=logout.events.post",
        "service.ranking:Integer=1000"
    },
    service = LifecycleAction.class
)
public class UninaSsoLogoutPostAction implements LifecycleAction {

    @Activate
    @Modified
    protected void activate(Map<String, Object> properties) {
        _configuration = ConfigurableUtil.createConfigurable(
            UninaSsoLogoutConfiguration.class, properties);

        Set<String> allowedHosts = new HashSet<>();

        Arrays.stream(_configuration.allowedHosts())
            .filter(value -> value != null)
            .flatMap(value -> Arrays.stream(value.split("[|,\\s]+")))
            .map(this::normalizeHost)
            .filter(host -> !host.isEmpty())
            .forEach(allowedHosts::add);

        _allowedHosts = Collections.unmodifiableSet(allowedHosts);

        if (_log.isInfoEnabled()) {
            _log.info(
                "UNINA SSO logout enabled for " + _allowedHosts.size() +
                    " virtual hosts");
        }
    }

    @Override
    public void processLifecycleEvent(LifecycleEvent lifecycleEvent)
        throws ActionException {

        HttpServletRequest request = lifecycleEvent.getRequest();
        HttpServletResponse response = lifecycleEvent.getResponse();

        String host = normalizeHost(request.getServerName());

        if (!_allowedHosts.contains(host)) {
            _log.warn(
                "Skipping external SSO logout for untrusted host: " + host);

            return;
        }

        if (response.isCommitted()) {
            _log.warn(
                "Skipping external SSO logout for host " + host +
                    " because the response is already committed");

            return;
        }

        String returnUrl = buildReturnUrl(request, host);
        String redirectUrl = buildMonokeeLogoutUrl(returnUrl);

        response.setHeader(
            "Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try {
            if (_log.isInfoEnabled()) {
                _log.info(
                    "Redirecting logout for host " + host +
                        " to Monokee/OpenAM logout flow");
            }

            response.sendRedirect(redirectUrl);
        }
        catch (IOException ioException) {
            throw new ActionException(ioException);
        }
    }

    private String buildMonokeeLogoutUrl(String returnUrl) {
        String openAmLogoutUrl =
            _configuration.openAmLogoutUrl() + "?goto=" +
                URLCodec.encodeURL(returnUrl);

        return _configuration.monokeeLogoutUrl() + "?domain_id=" +
            URLCodec.encodeURL(_configuration.domainId()) +
            "&is_dark=" + _configuration.darkMode() + "&goto=" +
            URLCodec.encodeURL(openAmLogoutUrl);
    }

    private String buildReturnUrl(HttpServletRequest request, String host) {
        String scheme = request.isSecure() ? "https" : "http";

        // Negli ambienti pubblicati tramite TLS termination il protocollo
        // esterno e HTTPS. La whitelist impedisce l'uso come open redirect.
        String forwardedProto = request.getHeader("X-Forwarded-Proto");

        if ((forwardedProto != null) &&
            forwardedProto.equalsIgnoreCase("https")) {

            scheme = "https";
        }

        return scheme + "://" + host + "/";
    }

    private String normalizeHost(String host) {
        if (host == null) {
            return "";
        }

        String normalizedHost = host.trim().toLowerCase(Locale.ROOT);
        int colonIndex = normalizedHost.indexOf(':');

        if (colonIndex >= 0) {
            normalizedHost = normalizedHost.substring(0, colonIndex);
        }

        return normalizedHost;
    }

    private static final Log _log = LogFactoryUtil.getLog(
        UninaSsoLogoutPostAction.class);

    private volatile Set<String> _allowedHosts = Collections.emptySet();
    private volatile UninaSsoLogoutConfiguration _configuration;
}
