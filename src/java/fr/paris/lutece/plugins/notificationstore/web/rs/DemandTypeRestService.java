/*
 * Copyright (c) 2002-2025, City of Paris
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

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Named;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.lang3.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.paris.lutece.plugins.grubusiness.business.demand.DemandType;
import fr.paris.lutece.plugins.notificationstore.business.DemandTypeHome;
import fr.paris.lutece.plugins.notificationstore.business.NotificationHome;
import fr.paris.lutece.plugins.notificationstore.service.DemandService;
import fr.paris.lutece.plugins.notificationstore.utils.NotificationStoreConstants;
import fr.paris.lutece.plugins.notificationstore.web.rs.swagger.SwaggerConstants;
import fr.paris.lutece.plugins.rest.service.RestConstants;
import fr.paris.lutece.util.json.ErrorJsonResponse;
import fr.paris.lutece.util.json.JsonResponse;
import fr.paris.lutece.util.json.JsonUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

/**
 * 
 * Service Rest DemandTypeRestService
 *
 */
@Path( RestConstants.BASE_PATH + NotificationStoreConstants.PLUGIN_NAME + NotificationStoreConstants.VERSION_PATH_V3
        + NotificationStoreConstants.PATH_DEMAND_TYPE )
@Api( RestConstants.BASE_PATH + NotificationStoreConstants.PLUGIN_NAME + NotificationStoreConstants.VERSION_PATH_V3
        + NotificationStoreConstants.PATH_DEMAND_TYPE )
public class DemandTypeRestService
{

    @Inject
    @Named( "notificationstore.demandService" )
    private DemandService _demandService;

    /**
     * Get DemandType List
     * 
     * @param nVersion
     *            the API version
     * @return the DemandType List
     */
    @GET
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get demand type list (stable, must be cached)", response = Response.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" ),
            @ApiResponse( code = 403, message = "Failure" )
    } )
    public Response getDemandTypeList(
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_DIRECT_MODE, value = SwaggerConstants.QUERY_PARAM_DIRECT_MODE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_DIRECT_MODE ) String strDirectMode )
    {
        List<DemandType> listDemandTypes = DemandTypeHome.getDemandTypesList( );

        if ( listDemandTypes.isEmpty( ) )
        {
            return Response.status( Response.Status.NO_CONTENT ).entity( JsonUtil.buildJsonResponse( new JsonResponse( "{}" ) ) ).build( );
        }

        if ( strDirectMode == null )
        {
            return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( listDemandTypes ) ) ).build( );
        }
        else
        {
            // direct response mode (old API mode)
            ObjectMapper _mapper = new ObjectMapper( );

            try
            {
                String strResult = _mapper.writeValueAsString( listDemandTypes );
                return Response.ok( strResult ).build( );
            }
            catch( JsonProcessingException e )
            {
                return Response.serverError( ).build( );
            }
        }
    }

    /**
     * Create DemandType
     *
     * @param strJson
     *            the JSON body representing the DemandType to create
     * @return the DemandType if created
     */
    @POST
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Response createDemandType( DemandType demandType )
    {

        if ( demandType == null || demandType.getIdDemandType( ) == null
        	|| StringUtils.isEmpty( demandType.getIdDemandType( ) ) || StringUtils.isEmpty( demandType.getLabel( ) )
                || StringUtils.isEmpty( demandType.getUrl( ) ) || StringUtils.isEmpty( demandType.getAppCode( ) ) )
        {
            return Response.status( Response.Status.BAD_REQUEST ).entity( JsonUtil.buildJsonResponse(
                    new ErrorJsonResponse( Response.Status.BAD_REQUEST.name( ), NotificationStoreConstants.MESSAGE_ERROR_BAD_REQUEST_EMPTY_PARAMETER ) ) )
                    .build( );
        }

        DemandTypeHome.create( demandType );

        return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( demandType ) ) ).build( );
    }

    /**
     * Modify DemandType
     *
     * @param nId
     *            the primary key of the DemandType to modify
     * @param strJson
     *            the JSON body representing the DemandType values to apply
     * @return the DemandType if modified
     */
    @PUT
    @Path( NotificationStoreConstants.PATH_ID )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Response modifyDemandType( @PathParam( NotificationStoreConstants.ID ) Integer nId, DemandType demandtypeInput )
    {
        if ( demandtypeInput == null || demandtypeInput.getIdDemandType( ) == null
        	|| StringUtils.isEmpty( demandtypeInput.getIdDemandType( ) ) || StringUtils.isEmpty( demandtypeInput.getLabel( ) )
                || StringUtils.isEmpty( demandtypeInput.getUrl( ) ) )
        {
            return Response.status( Response.Status.BAD_REQUEST ).entity( JsonUtil.buildJsonResponse(
                    new ErrorJsonResponse( Response.Status.BAD_REQUEST.name( ), NotificationStoreConstants.MESSAGE_ERROR_BAD_REQUEST_EMPTY_PARAMETER ) ) )
                    .build( );
        }

        Optional<DemandType> optDemandType = DemandTypeHome.findByPrimaryKey( nId );

        if ( !optDemandType.isPresent( ) )
        {
            return Response.status( Response.Status.NOT_FOUND )
                    .entity( JsonUtil.buildJsonResponse(
                            new ErrorJsonResponse( Response.Status.NOT_FOUND.name( ), NotificationStoreConstants.MESSAGE_ERROR_NOT_FOUND_RESOURCE ) ) )
                    .build( );
        }
        else
        {
            DemandType demandType = optDemandType.get( );
            demandType.setIdDemandType( demandtypeInput.getIdDemandType( ) );
            demandType.setLabel( demandtypeInput.getLabel( ) );
            demandType.setUrl( demandtypeInput.getUrl( ) );
            
            demandType.setAppCode( StringUtils.isEmpty( demandtypeInput.getAppCode( ) ) ? StringUtils.EMPTY : demandtypeInput.getAppCode( ) );
            demandType.setCategory( StringUtils.isEmpty( demandtypeInput.getCategory( ) ) ? StringUtils.EMPTY : demandtypeInput.getCategory( ) );
            demandType.setMetaData( (demandtypeInput.getMetaData( ) == null ) ? new HashMap<>() : demandtypeInput.getMetaData( ) );

            _demandService.updateDemandType( demandType );

            return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( demandType ) ) ).build( );
        }
    }

    /**
     * Delete DemandType
     * 
     * @param nVersion
     *            the API version
     * @param nId
     *            the nId
     * @return the DemandType List if deleted
     */
    @DELETE
    @Path( NotificationStoreConstants.PATH_ID )
    @Produces( MediaType.APPLICATION_JSON )
    public Response deleteDemandType( @PathParam( NotificationStoreConstants.ID ) int nId )
    {
        Optional<DemandType> optDemandType = DemandTypeHome.findByPrimaryKey( nId );

        if ( !optDemandType.isPresent( ) )
        {
            return Response.status( Response.Status.NOT_FOUND )
                    .entity( JsonUtil.buildJsonResponse(
                            new ErrorJsonResponse( Response.Status.NOT_FOUND.name( ), NotificationStoreConstants.MESSAGE_ERROR_NOT_FOUND_RESOURCE ) ) )
                    .build( );
        }

        // test if exists notifications that uses that demand_type
        if ( NotificationHome.existsNotificationWithDemandTypeId( optDemandType.get( ).getIdDemandType( ) ) )
        {
            return Response.status( Response.Status.FORBIDDEN )
                    .entity( JsonUtil.buildJsonResponse(
                            new ErrorJsonResponse( Response.Status.FORBIDDEN.name( ), NotificationStoreConstants.MESSAGE_ERROR_DEMAND_TYPE_ID_USED ) ) )
                    .build( );
        }

        DemandTypeHome.remove( optDemandType.get( ).getId( ) );

        return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( "{}" ) ) ).build( );
    }

    /**
     * Get DemandType
     * 
     * @param nVersion
     *            the API version
     * @param nId
     *            the nId
     * @return the DemandType
     */
    @GET
    @Path( NotificationStoreConstants.PATH_ID )
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get demand type (stable, must be cached)", response = Response.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" ),
            @ApiResponse( code = 404, message = "Not found" ), @ApiResponse( code = 403, message = "Failure" )
    } )
    public Response getDemandType(
            @ApiParam( name = NotificationStoreConstants.ID, value = SwaggerConstants.QUERY_PARAM_ID_DEMAND_TYPE_DESCRIPTION ) @PathParam( NotificationStoreConstants.ID ) Integer nId )
    {
        Optional<DemandType> optDemandType = DemandTypeHome.findByPrimaryKey( nId );
        if ( !optDemandType.isPresent( ) )
        {
            return Response.status( Response.Status.NOT_FOUND )
                    .entity( JsonUtil.buildJsonResponse(
                            new ErrorJsonResponse( Response.Status.NOT_FOUND.name( ), NotificationStoreConstants.MESSAGE_ERROR_NOT_FOUND_RESOURCE ) ) )
                    .build( );
        }

        return Response.status( Response.Status.OK ).entity( JsonUtil.buildJsonResponse( new JsonResponse( optDemandType.get( ) ) ) ).build( );
    }

}
