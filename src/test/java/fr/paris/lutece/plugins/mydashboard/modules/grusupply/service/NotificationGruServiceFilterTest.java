/*
 * Copyright (c) 2002-2026, City of Paris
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.paris.lutece.plugins.grubusiness.business.demand.Demand;
import fr.paris.lutece.plugins.grubusiness.business.demand.DemandType;
import fr.paris.lutece.plugins.grubusiness.business.notification.MyDashboardNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.mydashboard.modules.grusupply.business.DemandDashboard;

/**
 * The filters of the dashboard demands (date and keyword)
 */
public class NotificationGruServiceFilterTest
{
    private static final LocalDate DAY = LocalDate.of( 2026, 3, 14 );

    private static long epoch( LocalDate date )
    {
        return date.atStartOfDay( ZoneId.systemDefault( ) ).plusHours( 10 ).toInstant( ).toEpochMilli( );
    }

    private static DemandDashboard dashboard( String strTypeId, LocalDate created, String strSubject, LocalDate notified )
    {
        Demand demand = new Demand( );
        demand.setId( strTypeId + "-" + strSubject );
        demand.setTypeId( strTypeId );
        demand.setCreationDate( epoch( created ) );
        demand.setModifyDate( epoch( created ) );

        MyDashboardNotification myDashboardNotification = new MyDashboardNotification( );
        myDashboardNotification.setSubject( strSubject );
        Notification notification = new Notification( );
        notification.setDate( epoch( notified ) );
        notification.setMyDashboardNotification( myDashboardNotification );

        DemandDashboard dashboard = new DemandDashboard( );
        dashboard.setDemand( demand );
        dashboard.setListNotification( List.of( notification ) );
        return dashboard;
    }

    @Test
    public void testFilterByDateMatchesTheDemandOrANotification( )
    {
        DemandDashboard createdThatDay = dashboard( "1", DAY, "a", DAY.minusDays( 5 ) );
        DemandDashboard notifiedThatDay = dashboard( "1", DAY.minusDays( 9 ), "b", DAY );
        DemandDashboard other = dashboard( "1", DAY.minusDays( 9 ), "c", DAY.minusDays( 8 ) );

        List<DemandDashboard> result = new NotificationGruService( ).filterByDate( List.of( createdThatDay, notifiedThatDay, other ), DAY );

        assertEquals( List.of( createdThatDay, notifiedThatDay ), result );
    }

    @Test
    public void testFilterByKeywordMatchesTheNotificationOrTheDemandTypeLabel( )
    {
        DemandDashboard bySubject = dashboard( "1", DAY, "Votre facture de cantine", DAY );
        DemandDashboard byTypeLabel = dashboard( "7", DAY, "Rendez-vous confirmé", DAY );
        DemandDashboard other = dashboard( "2", DAY, "Autre", DAY );

        DemandType type = new DemandType( );
        type.setIdDemandType( "7" );
        type.setLabel( "Cantine scolaire" );

        List<DemandDashboard> result = new NotificationGruService( ).filterByKeyword( List.of( bySubject, byTypeLabel, other ), "cantine",
                List.of( type ) );

        assertEquals( List.of( bySubject, byTypeLabel ), result, "the keyword is searched in the notification and in the demand type label" );
    }

    @Test
    public void testFilterByKeywordWithoutNotification( )
    {
        DemandDashboard empty = new DemandDashboard( );

        assertTrue( new NotificationGruService( ).filterByKeyword( List.of( empty ), "x", List.of( ) ).isEmpty( ) );
    }
}
