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
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNERS OR CONTRIBUTORS BE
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
package fr.paris.lutece.plugins.mydashboard.modules.grusupply.util;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.paris.lutece.plugins.grubusiness.business.notification.MyDashboardNotification;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.test.LuteceTestCase;

/**
 * Tests of the XSS sanitizing of the dashboard notifications messages (LUT-29791). Fictitious data only.
 */
public class MydashboardGrusupplyUtilSanitizeTest extends LuteceTestCase
{
    private static final String XSS_SAMPLE = "<p>text</p><img src='1.gif' /><img src='2.gif' onError='alert(123);'/><script>alert(123);</script></p>";

    /**
     * The example of the ticket: the event handler and the script are removed, the rest is kept
     */
    public void testSanitizeHtmlRemovesXss( )
    {
        String strResult = MydashboardGrusupplyUtil.sanitizeHtml( XSS_SAMPLE );

        assertTrue( strResult, strResult.contains( "<p>text</p>" ) );
        assertTrue( strResult, strResult.contains( "src=\"1.gif\"" ) );
        assertTrue( strResult, strResult.contains( "src=\"2.gif\"" ) );
        assertFalse( strResult, strResult.toLowerCase( ).contains( "onerror" ) );
        assertFalse( strResult, strResult.toLowerCase( ).contains( "<script" ) );
        assertFalse( strResult, strResult.contains( "alert" ) );
    }

    /**
     * The usual markup of a notification is kept: table, inline style, mailto link with an e-mail address, accents
     */
    public void testSanitizeHtmlKeepsNotificationMarkup( )
    {
        String strHtml = "<table><tr><td>Démarche n°1</td></tr></table>"
                + "<p style=\"color: red\">Votre demande a été traitée.</p>"
                + "<a href=\"mailto:contact+test@example.org\">contact+test@example.org</a>";

        String strResult = MydashboardGrusupplyUtil.sanitizeHtml( strHtml );

        assertTrue( strResult, strResult.contains( "<table>" ) );
        assertTrue( strResult, strResult.contains( "<td>Démarche n°1</td>" ) );
        assertTrue( strResult, strResult.contains( "color:red" ) || strResult.contains( "color: red" ) );
        assertTrue( strResult, strResult.contains( "Votre demande a été traitée." ) );
        assertTrue( strResult, strResult.contains( "href=\"mailto:contact+test@example.org\"" ) );
        assertTrue( strResult, strResult.contains( ">contact+test@example.org</a>" ) );
    }

    /**
     * The messages of the notifications are sanitized in place, null values are skipped
     */
    public void testSanitizeNotificationMessages( )
    {
        MydashboardGrusupplyUtil.sanitizeNotificationMessages( null );

        List<Notification> listNotifications = new ArrayList<>( );
        listNotifications.add( null );
        listNotifications.add( new Notification( ) );

        Notification notificationWithoutMessage = new Notification( );
        notificationWithoutMessage.setMyDashboardNotification( new MyDashboardNotification( ) );
        listNotifications.add( notificationWithoutMessage );

        Notification notification = new Notification( );
        MyDashboardNotification myDashboardNotification = new MyDashboardNotification( );
        myDashboardNotification.setSubject( "Sujet <b>fictif</b>" );
        myDashboardNotification.setMessage( XSS_SAMPLE );
        notification.setMyDashboardNotification( myDashboardNotification );
        listNotifications.add( notification );

        MydashboardGrusupplyUtil.sanitizeNotificationMessages( listNotifications );

        String strMessage = myDashboardNotification.getMessage( );
        assertTrue( strMessage, strMessage.contains( "<p>text</p>" ) );
        assertFalse( strMessage, strMessage.toLowerCase( ).contains( "onerror" ) );
        assertFalse( strMessage, strMessage.toLowerCase( ).contains( "<script" ) );
        assertTrue( StringUtils.isEmpty( notificationWithoutMessage.getMyDashboardNotification( ).getMessage( ) ) );
        // Only the message is sanitized: the subject is escaped by the template
        assertEquals( "Sujet <b>fictif</b>", myDashboardNotification.getSubject( ) );
    }
}
