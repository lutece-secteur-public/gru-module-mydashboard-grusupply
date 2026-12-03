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

import java.util.List;
import java.util.Map;


import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.demand.Demand;
import fr.paris.lutece.plugins.grubusiness.business.demand.DemandCategory;
import fr.paris.lutece.plugins.grubusiness.business.demand.DemandType;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.DemandResult;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.NotificationResult;
import fr.paris.lutece.plugins.grubusiness.service.notification.NotificationException;
import fr.paris.lutece.plugins.mydashboard.modules.grusupply.business.DemandDashboard;
import fr.paris.lutece.plugins.notificationstore.v1.web.service.NotificationStoreService;
import fr.paris.lutece.portal.service.util.AppException;
import fr.paris.lutece.portal.service.util.CdiHelper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import fr.paris.lutece.portal.service.util.AppLogService;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * 
 * NotificationGruService
 *
 */
@ApplicationScoped
public class NotificationGruService
{
    /** The notification store service of plugin-myluteceuser-gu (v7: the first bean of its type) */
    public static final String DEFAULT_NOTIFICATION_STORE_SERVICE = "myluteceuser-gu.notificationstore.service";

    private static final String    DESC                            = "DESC";

    @Inject
    @ConfigProperty( name = "mydashboard-grusupply.notificationstore.service", defaultValue = DEFAULT_NOTIFICATION_STORE_SERVICE )
    private String _strNotificationStoreServiceName;

    @Inject
    private Instance<NotificationStoreService> _notificationStoreServices;

    private volatile NotificationStoreService _notificationStoreService;

    /**
     * The notification store service: a bean of another plugin, looked up by its name when first needed
     *
     * @return the service
     */
    private NotificationStoreService notificationStoreService( )
    {
        if ( _notificationStoreService == null )
        {
            try
            {
                _notificationStoreService = CdiHelper.resolve( _notificationStoreServices, _strNotificationStoreServiceName );
            }
            catch( RuntimeException e )
            {
                throw new AppException( "No bean of type NotificationStoreService named '" + _strNotificationStoreServiceName
                        + "' (property mydashboard-grusupply.notificationstore.service): plugin-myluteceuser-gu or another plugin must produce it", e );
            }
        }
        return _notificationStoreService;
    }

    /**
     * Gets list of demand
     * 
     * @param strCustomerId
     * @param strIndex
     * @param strLimitResult
     * @param strNotificationType
     * @return list of demand
     */
    public DemandResult getListDemand( String strCustomerId, String strIndex, String strLimitResult, String strNotificationType )
    {
        if ( StringUtils.isBlank( strCustomerId ) )
        {
            // No customer id (no identity for the user, or the identity store failed and logged it): the store
            // refuses a call without customer id (HTTP 400), so it is not called
            return null;
        }
        try
        {
            return notificationStoreService( ).getListDemand( strCustomerId, null, strIndex, strLimitResult, strNotificationType, DESC );
        }
        catch ( NotificationException | AppException e )
        {
            AppLogService.error( "Une erreur s'est produite lors de la récupération de la liste des demandes de l'utilisateur {}", strCustomerId, e );
        }
        
        return null;
    }

    /**
     * Gets list of demand by list of status
     * 
     * @param strCustomerId
     * @param strListStatus
     * @param strIdsDemandType
     * @param strIndex
     * @param strLimitResult
     * @param strNotificationType
     * @param strCategoryCode
     * @return list of demand by list of status
     */
    public DemandResult getListDemandByStatus( String strCustomerId, String strListStatus, String strIdsDemandType, String strIndex, String strLimitResult, String strNotificationType, String strCategoryCode )
    {
        if ( StringUtils.isBlank( strCustomerId ) )
        {
            // No customer id (no identity for the user, or the identity store failed and logged it): the store
            // refuses a call without customer id (HTTP 400), so it is not called
            return null;
        }
        try
        {
            return notificationStoreService( ).getListOfDemandByStatus( strCustomerId, strListStatus, strIdsDemandType, strIndex, strLimitResult, strNotificationType, strCategoryCode );
        }
        catch ( NotificationException | AppException e )
        {
            AppLogService.error( "Une erreur s'est produite lors de la récupération de la liste des demandes par statut de l'utilisateur {}", strCustomerId, e );
        }
        
        return null;
    }
    

    /**
     * Get list of notification
     * @param strCustomerId
     * @param listDemandPairs
     *            list of maps with keys "demandId" and "demandTypeId"
     * @param strNotificationType
     * @return list of notification
     */
    public NotificationResult getListNotification( String strCustomerId, List<Map<String, String>> listDemandPairs, String strNotificationType)
    {        
        if ( StringUtils.isBlank( strCustomerId ) )
        {
            // No customer id (no identity for the user, or the identity store failed and logged it): the store
            // refuses a call without customer id (HTTP 400), so it is not called
            return null;
        }
        try
        {   
            return notificationStoreService( ).getNotificationsByDemandList(strCustomerId, listDemandPairs, strNotificationType);
        } catch ( NotificationException | AppException e )
        {
            AppLogService.error( "Une erreur s'est produite lors de la récupération de la liste des notifications de l'utilisateur {}", strCustomerId, e );
        }
        return null;
    }

    /**
     * Get list of demand types
     * 
     * @return list of demand type
     */
    public List<DemandType> getListDemandType( )
    {
        try
        {
            return notificationStoreService( ).getDemandTypes( );
            
        } catch ( Exception e )
        {
            AppLogService.error( "Une erreur s'est produite lors de la récupération de la liste des types de demande", e );  
        }
        return Collections.emptyList();
    }

    /**
     * Get list of demand types matching the given category, and also containing an entry in its metadata as such :
     * - the given tag for key
     * - "true" for value
     *
     * @param tag - the tag. if tag is blank, the result will be an empty list.
     * @param category - the category. if category is blank, no filter will be applied on the category.
     * @return list of filtered demand type
     */
    public List<DemandType> getListDemandTypeByTagAndCategory( final String tag, final String category )
    {
        if ( StringUtils.isBlank( tag ) )
        {
            return List.of( );
        }
        return getListDemandType( ).stream( ).filter( dt -> dt.getMetaData( ) != null )
                                             .filter( dt -> "true".equalsIgnoreCase( dt.getMetaData( ).get( tag ) ) )
                                             .filter( dt -> StringUtils.isBlank( category ) || category.equalsIgnoreCase( dt.getCategory( ) ) )
                                             .collect(Collectors.toList());
    }
    
    /**
     * Get list of demand types matching the given category, and also NOT containing an entry in its metadata as such :
     * - key contained in the given tags list
     * - "true" for value
     * @param tags - the tags that should NOT be present in the metadata.
     * @param category - the category. if category is blank, no filter will be applied on the category.
     * @return list of filtered demand types
    */
    public List<DemandType> getListUntaggedDemandTypeByCategory( final List<String> tags, final String category )
    {
        return getListDemandType( ).stream( ).filter(dt -> dt.getMetaData() == null || dt.getMetaData().entrySet().stream().allMatch(e -> !tags.contains(e.getKey()) || !"true".equalsIgnoreCase(e.getValue())))
                                             .filter(dt -> StringUtils.isBlank( category ) || category.equalsIgnoreCase( dt.getCategory( ) ) )
                                             .collect(Collectors.toList());
    }
    
    /**
     * Get list of demand categories
     * @return list of demand categories
     */
    public List<DemandCategory> getListDemandCategories( )
    {
        try
        {
            return notificationStoreService( ).getCategoriesList( );
            
        } catch ( Exception e )
        {
            AppLogService.error( "Une erreur s'est produite lors de la récupération de la liste des catégories", e );  
        }
        return Collections.emptyList(); 
    }
    
    /**
     * Filter demand by date
     * 
     * @return list of demand dashboard filtered by date
     */
    public List<DemandDashboard> filterByDate( List<DemandDashboard> listDemandDashboards, LocalDate inputLocalDate )
    {
        List<DemandDashboard> filteredList = new ArrayList<>( );

        for ( DemandDashboard dashboard : listDemandDashboards )
        {
            Demand demand = dashboard.getDemand( );
            List<Notification> notifications = dashboard.getListNotification( );

            boolean matchesDate = false;

            if ( demand != null )
            {
                LocalDate creationDate = Instant.ofEpochMilli( demand.getCreationDate( ) ).atZone( ZoneId.systemDefault( ) ).toLocalDate( );
                LocalDate modifyDate = Instant.ofEpochMilli( demand.getModifyDate( ) ).atZone( ZoneId.systemDefault( ) ).toLocalDate( );
                if ( creationDate.equals( inputLocalDate ) || modifyDate.equals( inputLocalDate ) )
                {
                    matchesDate = true;
                }
            }
            
            if ( !matchesDate && notifications != null )
            {
                for ( Notification notif : notifications )
                {
                    if ( notif.getDate( ) != null )
                    {
                        LocalDate notifDate = Instant.ofEpochMilli( notif.getDate( ) ).atZone( ZoneId.systemDefault( ) ).toLocalDate( );
                        if ( notifDate.equals( inputLocalDate ) )
                        {
                            matchesDate = true;
                            break;
                        }
                    }
                }
            }
            
            if ( matchesDate )
            {
                filteredList.add( dashboard );
            }
        }

        return filteredList;
    }
    
    /**
     * Filter demand by keyword
     * 
     * @return list of demand dashboard filtered by keyword
     */
    public List<DemandDashboard> filterByKeyword( List<DemandDashboard> listDemandDashboards, String inputKeyword, List<DemandType> listDemandType )
    {
        List<DemandDashboard> filteredList = new ArrayList<>( );

        for ( DemandDashboard dashboard : listDemandDashboards )
        {
            List<Notification> notifications = dashboard.getListNotification( );

            boolean matchesKeyword = false;

            if ( notifications != null )
            {
                for ( Notification notif : notifications )
                {
                    if ( notif.getMyDashboardNotification( ) != null )
                    {
                        if ( notif.getMyDashboardNotification( ).getMessage( ) != null && notif.getMyDashboardNotification( ).getMessage( ).toLowerCase( ).contains( inputKeyword ) )
                        {
                            matchesKeyword = true;
                            break;
                        }

                        if ( notif.getMyDashboardNotification( ).getStatusText( ) != null && notif.getMyDashboardNotification( ).getStatusText( ).toLowerCase( ).contains( inputKeyword ) )
                        {
                            matchesKeyword = true;
                            break;
                        }

                        if ( notif.getMyDashboardNotification( ).getSubject( ) != null && notif.getMyDashboardNotification( ).getSubject( ).toLowerCase( ).contains( inputKeyword ) )
                        {
                            matchesKeyword = true;
                            break;
                        }

                        if ( notif.getMyDashboardNotification( ).getSenderName( ) != null && notif.getMyDashboardNotification( ).getSenderName( ).toLowerCase( ).contains( inputKeyword ) )
                        {
                            matchesKeyword = true;
                            break;
                        }
                    }
                }
            }
            
            Demand demand = dashboard.getDemand( );
            if ( demand != null && demand.getTypeId( ) != null && listDemandType != null )
            {
                for ( DemandType demandType : listDemandType )
                {
                    if ( String.valueOf( demandType.getIdDemandType( ) ).equals( demand.getTypeId( ) ) && 
                         demandType.getLabel( ) != null && demandType.getLabel( ).toLowerCase( ).contains( inputKeyword ) )
                    {
                        matchesKeyword = true;
                        break;
                    }
                }
            }

            if ( matchesKeyword )
            {
                filteredList.add( dashboard );
            }
        }

        return filteredList;
    }
    
}