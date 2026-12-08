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
package fr.paris.lutece.plugins.notificationstore.web.rs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import javax.ws.rs.core.Response;

import org.junit.Test;

import fr.paris.lutece.plugins.notificationstore.utils.NotificationStoreConstants;

/**
 * Test the parameters validation of the last notifications API (no database needed)
 */
public class NotificationRestServiceTest
{
    private final NotificationRestService _service = new NotificationRestService( );

    /**
     * customerId is mandatory
     */
    @Test
    public void testGetLastNotificationsMissingCustomerId( )
    {
        assertBadRequest( _service.getLastNotifications( null, null, "3", null ), NotificationStoreConstants.MESSAGE_ERROR_DEMAND );
        assertBadRequest( _service.getLastNotifications( "", null, "3", null ), NotificationStoreConstants.MESSAGE_ERROR_DEMAND );
    }

    /**
     * limitResult, if present, must be a strictly positive integer
     */
    @Test
    public void testGetLastNotificationsInvalidLimit( )
    {
        for ( String strLimit : new String [ ] {
                "abc", "1.5", "0x10", "-2", "0", "99999999999"
        } )
        {
            assertBadRequest( _service.getLastNotifications( "cuid", null, strLimit, null ), NotificationStoreConstants.MESSAGE_ERROR_INVALID_LIMIT_FORMAT );
        }
    }

    /**
     * offset, if present, must be a positive integer
     */
    @Test
    public void testGetLastNotificationsInvalidOffset( )
    {
        for ( String strOffset : new String [ ] {
                "abc", "1.5", "-1", "99999999999"
        } )
        {
            assertBadRequest( _service.getLastNotifications( "cuid", null, "3", strOffset ), NotificationStoreConstants.MESSAGE_ERROR_INVALID_OFFSET_FORMAT );
        }
    }

    /**
     * notificationType, if present, must be a known notification type
     */
    @Test
    public void testGetLastNotificationsInvalidNotificationType( )
    {
        assertBadRequest( _service.getLastNotifications( "cuid", "UNKNOWN", null, null ), NotificationStoreConstants.MESSAGE_ERROR_INVALID_NOTIFICATION_TYPE );
        assertBadRequest( _service.getLastNotifications( "cuid", "mydashboard", null, null ), NotificationStoreConstants.MESSAGE_ERROR_INVALID_NOTIFICATION_TYPE );
    }

    private static void assertBadRequest( Response response, String strExpectedMessage )
    {
        assertEquals( Response.Status.BAD_REQUEST.getStatusCode( ), response.getStatus( ) );
        assertTrue( response.getEntity( ).toString( ).contains( strExpectedMessage ) );
    }
}
