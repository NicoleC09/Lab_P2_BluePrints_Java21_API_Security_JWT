package co.edu.eci.blueprints.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "blueprints.security")
public class RsaKeyProperties {
	private String issuer;
	private Integer tokenTtlSeconds;

	public String getIssuer() {
		return issuer;
	}

	public void setIssuer(String issuer) {
		this.issuer = issuer;
	}

	public Integer getTokenTtlSeconds() {
		return tokenTtlSeconds;
	}

	public void setTokenTtlSeconds(Integer tokenTtlSeconds) {
		this.tokenTtlSeconds = tokenTtlSeconds;
	}
}
