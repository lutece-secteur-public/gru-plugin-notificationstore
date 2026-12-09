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
package fr.paris.lutece.plugins.notificationstore.service;

import java.util.HashMap;
import java.util.Map;

import fr.paris.lutece.plugins.grubusiness.business.demand.Demand;
import fr.paris.lutece.plugins.grubusiness.business.demand.DemandType;
import fr.paris.lutece.plugins.notificationstore.business.DemandTypeHome;
import fr.paris.lutece.portal.service.spring.SpringContextService;
import fr.paris.lutece.test.LuteceTestCase;

/**
 * Tests of the demand type label added in the demand metadata
 */
public class DemandTypeLabelTest extends LuteceTestCase
{
    private static final String TYPE_ID = "999901";
    private static final String TYPE_ID_UNKNOWN = "999902";

    public void testAddDemandTypeLabel( )
    {
        DemandService demandService = SpringContextService.getBean( "notificationstore.demandService" );

        DemandType demandType = new DemandType( );
        demandType.setIdDemandType( TYPE_ID );
        demandType.setLabel( "Type de test" );
        demandType.setCategory( "" );
        demandType.setUrl( "" );
        demandType.setAppCode( "" );
        demandType.setMetaData( new HashMap<>( ) );
        DemandTypeHome.create( demandType );

        try
        {
            // metaData null, known type
            Demand demand = new Demand( );
            demand.setTypeId( TYPE_ID );
            demand.setMetaData( null );
            demandService.addDemandTypeLabel( demand );
            assertEquals( "Type de test", demand.getMetaData( ).get( DemandService.METADATA_DEMAND_TYPE_LABEL ) );

            // unknown type : nothing added
            Demand demandUnknown = new Demand( );
            demandUnknown.setTypeId( TYPE_ID_UNKNOWN );
            demandUnknown.setMetaData( null );
            demandService.addDemandTypeLabel( demandUnknown );
            assertTrue( demandUnknown.getMetaData( ) == null || !demandUnknown.getMetaData( ).containsKey( DemandService.METADATA_DEMAND_TYPE_LABEL ) );

            // existing metaData kept
            Map<String, String> mapMetaData = new HashMap<>( );
            mapMetaData.put( "key", "value" );
            Demand demandWithMetaData = new Demand( );
            demandWithMetaData.setTypeId( TYPE_ID );
            demandWithMetaData.setMetaData( mapMetaData );
            demandService.addDemandTypeLabel( demandWithMetaData );
            assertEquals( "value", demandWithMetaData.getMetaData( ).get( "key" ) );
            assertEquals( "Type de test", demandWithMetaData.getMetaData( ).get( DemandService.METADATA_DEMAND_TYPE_LABEL ) );

            // label updated : the cache is reset
            demandType.setLabel( "Type de test modifié" );
            demandService.updateDemandType( demandType );
            Demand demandAfterUpdate = new Demand( );
            demandAfterUpdate.setTypeId( TYPE_ID );
            demandService.addDemandTypeLabel( demandAfterUpdate );
            assertEquals( "Type de test modifié", demandAfterUpdate.getMetaData( ).get( DemandService.METADATA_DEMAND_TYPE_LABEL ) );
        }
        finally
        {
            DemandTypeHome.remove( demandType.getId( ) );
            demandService.resetCache( );
        }
    }
}
