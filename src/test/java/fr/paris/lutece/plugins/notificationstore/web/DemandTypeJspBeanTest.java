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
package fr.paris.lutece.plugins.notificationstore.web;

import fr.paris.lutece.plugins.grubusiness.business.demand.DemandType;
import fr.paris.lutece.plugins.notificationstore.business.DemandTypeHome;
import fr.paris.lutece.portal.business.right.Right;
import fr.paris.lutece.portal.business.user.AdminUser;
import fr.paris.lutece.portal.service.admin.AdminAuthenticationService;
import fr.paris.lutece.portal.service.security.SecurityTokenService;
import fr.paris.lutece.test.LuteceTestCase;
import fr.paris.lutece.test.MokeHttpServletRequest;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletResponse;

/**
 * Tests that the demand type id and the application code cannot be modified from the back office form
 */
public class DemandTypeJspBeanTest extends LuteceTestCase
{
    private static final String RIGHT = "NOTIFICATIONSTORE_DEMANDTYPE_MANAGEMENT";
    private static final String ACTION_MODIFY_DEMANDTYPE = "modifyDemandType";
    private static final String VIEW_MODIFY_DEMANDTYPE = "view=modifyDemandType";
    private static final String VIEW_MANAGE_DEMANDTYPES = "view=manageDemandTypes";

    private static final String ID_DEMAND_TYPE = "junit_demand_type_id";
    private static final String APP_CODE = "junit_app_code";
    private static final String LABEL = "junit label";
    private static final String URL = "https://example.test/demand";

    private DemandType _demandType;

    @Override
    protected void setUp( ) throws Exception
    {
        super.setUp( );
        _demandType = new DemandType( );
        _demandType.setIdDemandType( ID_DEMAND_TYPE );
        _demandType.setAppCode( APP_CODE );
        _demandType.setLabel( LABEL );
        _demandType.setUrl( URL );
        DemandTypeHome.create( _demandType );
    }

    @Override
    protected void tearDown( ) throws Exception
    {
        DemandTypeHome.remove( _demandType.getId( ) );
        super.tearDown( );
    }

    public void testModifyIdDemandTypeIsRejected( ) throws Exception
    {
        String strRedirect = submitModification( ID_DEMAND_TYPE + "_modified", APP_CODE, LABEL + " modified" );

        assertTrue( strRedirect, strRedirect.contains( VIEW_MODIFY_DEMANDTYPE ) );
        assertUnchanged( );
    }

    public void testModifyAppCodeIsRejected( ) throws Exception
    {
        String strRedirect = submitModification( ID_DEMAND_TYPE, APP_CODE + "_modified", LABEL + " modified" );

        assertTrue( strRedirect, strRedirect.contains( VIEW_MODIFY_DEMANDTYPE ) );
        assertUnchanged( );
    }

    public void testModifyOtherFieldsIsAccepted( ) throws Exception
    {
        String strRedirect = submitModification( ID_DEMAND_TYPE, APP_CODE, LABEL + " modified" );

        assertTrue( strRedirect, strRedirect.contains( VIEW_MANAGE_DEMANDTYPES ) );
        DemandType demandTypeStored = DemandTypeHome.findByPrimaryKey( _demandType.getId( ) ).get( );
        assertEquals( ID_DEMAND_TYPE, demandTypeStored.getIdDemandType( ) );
        assertEquals( APP_CODE, demandTypeStored.getAppCode( ) );
        assertEquals( LABEL + " modified", demandTypeStored.getLabel( ) );
    }

    /**
     * Opens the modification form, then submits it with the given values
     * 
     * @return the URL the submission redirects to
     */
    private String submitModification( String strIdDemandType, String strAppCode, String strLabel ) throws Exception
    {
        MokeHttpServletRequest request = new MokeHttpServletRequest( );
        registerAdminUser( request );

        DemandTypeJspBean bean = new DemandTypeJspBean( );
        bean.init( request, RIGHT );

        request.addMokeParameters( "id", String.valueOf( _demandType.getId( ) ) );
        bean.getModifyDemandType( request );

        request.addMokeParameters( "action", ACTION_MODIFY_DEMANDTYPE );
        request.addMokeParameters( "id_demand_type", strIdDemandType );
        request.addMokeParameters( "app_code", strAppCode );
        request.addMokeParameters( "label", strLabel );
        request.addMokeParameters( "url", URL );
        request.addMokeParameters( SecurityTokenService.PARAMETER_TOKEN,
                SecurityTokenService.getInstance( ).getToken( request, ACTION_MODIFY_DEMANDTYPE ) );

        StringBuilder sbRedirect = new StringBuilder( );
        bean.processController( request, redirectRecorder( sbRedirect ) );

        return sbRedirect.toString( );
    }

    /**
     * The unit testing library has no mock response: this one only records the redirection URL
     */
    private static HttpServletResponse redirectRecorder( StringBuilder sbRedirect )
    {
        return (HttpServletResponse) Proxy.newProxyInstance( HttpServletResponse.class.getClassLoader( ), new Class<?> [ ] {
                HttpServletResponse.class
        }, ( proxy, method, args ) -> {
            if ( "sendRedirect".equals( method.getName( ) ) )
            {
                sbRedirect.append( args [0] );
            }
            return null;
        } );
    }

    /**
     * Registers in the request session an admin user that has the right of the feature
     */
    private void registerAdminUser( MokeHttpServletRequest request ) throws Exception
    {
        Right right = new Right( );
        right.setId( RIGHT );

        Map<String, Right> mapRights = new HashMap<>( );
        mapRights.put( RIGHT, right );

        AdminUser user = new AdminUser( );
        user.setAccessCode( "admin" ); // admin user of the core init data
        user.setStatus( AdminUser.ACTIVE_CODE );
        user.setRights( mapRights );
        AdminAuthenticationService.getInstance( ).registerUser( request, user );
    }

    private void assertUnchanged( )
    {
        DemandType demandTypeStored = DemandTypeHome.findByPrimaryKey( _demandType.getId( ) ).get( );
        assertEquals( ID_DEMAND_TYPE, demandTypeStored.getIdDemandType( ) );
        assertEquals( APP_CODE, demandTypeStored.getAppCode( ) );
        assertEquals( LABEL, demandTypeStored.getLabel( ) );
    }
}
