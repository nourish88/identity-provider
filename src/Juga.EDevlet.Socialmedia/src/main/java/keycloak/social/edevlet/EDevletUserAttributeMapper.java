package keycloak.social.edevlet;

import org.keycloak.broker.oidc.mappers.AbstractJsonUserAttributeMapper;

public class EDevletUserAttributeMapper extends AbstractJsonUserAttributeMapper {

	private static final String[] cp = new String[] { EDevletIdentityProviderFactory.PROVIDER_ID };

	@Override
	public String[] getCompatibleProviders() {
		return cp;
	}

	@Override
	public String getId() {
		return "edevlet-user-attribute-mapper";
	}

}