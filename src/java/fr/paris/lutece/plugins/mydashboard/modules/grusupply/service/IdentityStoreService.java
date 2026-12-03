/*
 * Copyright (c) 2002-2023, City of Paris
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions
 * are met:
 *
 *  1. Redistributions of source code must retain the above copyright notice
 *     and the following disclaimer.
 *
 *  2. Redistributions in binary form must reproduce the above copyright notice
 *     and the following disclaimer in the documentation and/or other materials
 *     provided with the distribution.
 *
 *  3. Neither the name of 'Mairie de Paris' nor 'Lutece' nor the names of its
 *     contributors may be used to endorse or promote products derived from
 *     this software without specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDERS OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF THE
 * POSSIBILITY OF SUCH DAMAGE.
 *
 * License 1.0
 */
package fr.paris.lutece.plugins.mydashboard.modules.grusupply.service;



import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.AuthorType;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.IdentityDto;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.RequestAuthor;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.common.ResponseStatusType;
import fr.paris.lutece.plugins.identitystore.v3.web.rs.dto.search.IdentitySearchResponse;
import fr.paris.lutece.plugins.identitystore.v3.web.service.IdentityServiceExtended;
import fr.paris.lutece.plugins.identitystore.web.exception.IdentityStoreException;
import fr.paris.lutece.portal.service.util.CdiHelper;
import org.eclipse.microprofile.config.ConfigProvider;
import fr.paris.lutece.portal.service.util.AppException;
import fr.paris.lutece.portal.service.util.AppLogService;
import fr.paris.lutece.portal.service.util.AppPropertiesService;

/**
 * 
 * IdentityStoreService
 *
 */
public class IdentityStoreService
{
    // BEAN
    public static final String  BEAN_IDENTITY_STORE_NAME            = "myluteceuser-gu.identitystore.service";
    public static final String  PROPERTY_IDENTITY_CLIENT_CODE       = AppPropertiesService.getProperty( "myluteceusergu.identitystore.client.code", "MyDashboard" );

    /** Configuration key of the identity store service bean (a bean of plugin-myluteceuser-gu by default) */
    public static final String  PROPERTY_IDENTITY_STORE_SERVICE     = "mydashboard-grusupply.identitystore.service";

    /**
     * The identity store service: a bean of another plugin, looked up by its name when first needed
     *
     * @return the service
     */
    private static IdentityServiceExtended identityService( )
    {
        if ( _identityService == null )
        {
            String strBeanName = ConfigProvider.getConfig( ).getOptionalValue( PROPERTY_IDENTITY_STORE_SERVICE, String.class ).orElse( BEAN_IDENTITY_STORE_NAME );
            try
            {
                _identityService = CdiHelper.getReference( IdentityServiceExtended.class, strBeanName );
            }
            catch( RuntimeException e )
            {
                throw new AppException( "No bean of type IdentityServiceExtended named '" + strBeanName + "' (property " + PROPERTY_IDENTITY_STORE_SERVICE
                        + "): plugin-myluteceuser-gu or another plugin must produce it", e );
            }
        }
        return _identityService;
    }

    private static volatile IdentityServiceExtended _identityService;
    
    /**
     * Constructor
     */
    private IdentityStoreService( )
    {

    }

    /**
     * Get identity by guid
     * @param strGuid
     * @return the identity find
     */
    public static IdentityDto getIdentityByGuid( String strGuid)
    {
        IdentityDto identity = null;

        RequestAuthor requestAuthor = new RequestAuthor( );
        requestAuthor.setName( PROPERTY_IDENTITY_CLIENT_CODE );
        requestAuthor.setType( AuthorType.owner );
        
        try
        {
            IdentitySearchResponse response = identityService( ).getIdentityByConnectionId( strGuid, PROPERTY_IDENTITY_CLIENT_CODE, requestAuthor );

            if ( response != null && !ResponseStatusType.NOT_FOUND.equals( response.getStatus( ).getType( ) ) 
                    && response.getIdentities( ) != null && !response.getIdentities( ).isEmpty( ) )
            {
                identity = response.getIdentities( ).get( 0 );
            }
        } catch ( IdentityStoreException | AppException ine )
        {
            AppLogService.error( "Error getting Identity with guid {} ", strGuid, ine );
        }
        return identity;

    }
}