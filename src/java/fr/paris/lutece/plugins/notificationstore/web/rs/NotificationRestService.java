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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import fr.paris.lutece.plugins.grubusiness.business.notification.EnumNotificationType;
import fr.paris.lutece.plugins.grubusiness.business.notification.Notification;
import fr.paris.lutece.plugins.grubusiness.business.notification.NotificationFilter;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.NotificationResult;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.SearchResult;
import fr.paris.lutece.plugins.grubusiness.business.web.rs.responseStatus.ResponseStatusFactory;
import fr.paris.lutece.plugins.notificationstore.business.NotificationHome;
import fr.paris.lutece.plugins.notificationstore.service.NotificationService;
import fr.paris.lutece.plugins.notificationstore.utils.NotificationStoreConstants;
import fr.paris.lutece.plugins.notificationstore.utils.NotificationStoreUtils;
import fr.paris.lutece.plugins.notificationstore.web.rs.swagger.SwaggerConstants;
import fr.paris.lutece.plugins.rest.service.RestConstants;
import fr.paris.lutece.portal.service.util.AppPropertiesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;

@Path( RestConstants.BASE_PATH + NotificationStoreConstants.PLUGIN_NAME + NotificationStoreConstants.VERSION_PATH_V3 )
@Api( RestConstants.BASE_PATH + NotificationStoreConstants.PLUGIN_NAME + NotificationStoreConstants.VERSION_PATH_V3 )
public class NotificationRestService
{

    /**
     * Gets notification by parameters
     *
     * @param strIdDemand
     */
    @GET
    @Path( NotificationStoreConstants.PATH_NOTIFICATION )
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get the notification", response = NotificationResult.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" ),
            @ApiResponse( code = 403, message = "Failure" )
    } )
    public Response getNotification(
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_ID_DEMAND, value = SwaggerConstants.QUERY_PARAM_ID_DEMAND_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_ID_DEMAND ) String strIdDemand,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_ID_DEMAND_TYPE, value = SwaggerConstants.QUERY_PARAM_ID_DEMAND_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_ID_DEMAND_TYPE ) String strIdDemandType,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID, value = SwaggerConstants.QUERY_PARAM_CUSTOMER_ID_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID ) String strCustomerId,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE, value = SwaggerConstants.QUERY_PARAM_NOTIFICATION_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE ) String strNotificationType,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_DATE, value = SwaggerConstants.QUERY_PARAM_NOTIFICATION_TYPE_DATE ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_DATE ) long lDate )
    {
        NotificationResult result = new NotificationResult( );

        if ( StringUtils.isNotEmpty( strIdDemand ) && StringUtils.isNotEmpty( strIdDemandType ) && StringUtils.isNotEmpty( strCustomerId )
                &&  lDate > 0 && StringUtils.isNotEmpty( strNotificationType ) )
        {

            final Notification notification = NotificationService.instance( ).getNotification( strIdDemand, strIdDemandType, strCustomerId, strNotificationType, lDate );

            if ( Objects.nonNull( notification ) )
            {
                result.setNotifications( List.of( notification ) );
                result.setStatus( ResponseStatusFactory.ok( ) );
                return Response.status( Response.Status.OK ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
            }
            else
            {
                result.setStatus( ResponseStatusFactory.notFound( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_NOT_FOUND_RESOURCE ) );
                return Response.status( Response.Status.NOT_FOUND ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
            }

        }
        else
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ALL_REQUIRED )
                    .setMessageKey( SearchResult.ERROR_FIELD_MANDATORY ) );

            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }
    }

    /**
     * process the notification
     * 
     * @param strJson
     *            The JSON flow
     * @return The response
     */
    @POST
    @Path( NotificationStoreConstants.PATH_NOTIFICATION )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Response notification( String strJson )
    {
        return NotificationService.instance( ).newNotification( strJson );
    }

    /**
     * store the notification event
     * 
     * @param strJson
     *            The JSON flow
     * @return The response
     */
    @POST
    @Path( NotificationStoreConstants.PATH_NOTIFICATION_EVENT )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    public Response notificationEvent( String strJson )
    {
        return NotificationService.instance( ).newNotificationEvent( strJson );
    }

    /**
     * Gets list of notification
     * 
     * @param strIdDemand
     */
    @GET
    @Path( NotificationStoreConstants.PATH_NOTIFICATION + NotificationStoreConstants.PATH_LIST )
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get the notifications of a demand", response = NotificationResult.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" ),
            @ApiResponse( code = 403, message = "Failure" )
    } )
    public Response getListNotification(
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_ID_DEMAND, value = SwaggerConstants.QUERY_PARAM_ID_DEMAND_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_ID_DEMAND ) String strIdDemand,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_ID_DEMAND_TYPE, value = SwaggerConstants.QUERY_PARAM_ID_DEMAND_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_ID_DEMAND_TYPE ) String strIdDemandType,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID, value = SwaggerConstants.QUERY_PARAM_CUSTOMER_ID_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID ) String strCustomerId,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE, value = SwaggerConstants.QUERY_PARAM_NOTIFICATION_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE ) String strNotificationType )
    {
        NotificationResult result = new NotificationResult( );

        if ( StringUtils.isNotEmpty( strIdDemand ) && StringUtils.isNotEmpty( strIdDemandType ) && StringUtils.isNotEmpty( strCustomerId ) )
        {
            NotificationFilter filter = new NotificationFilter( );
            if ( StringUtils.isNotEmpty( strNotificationType ) )
            {
                filter.getListNotificationType( ).add( EnumNotificationType.valueOf( strNotificationType ) );
            }

            List<Notification> notifications = NotificationHome.getByDemandIdTypeIdCustomerId( strIdDemand, strIdDemandType, strCustomerId, filter );

            result.setNotifications( notifications );
            result.setStatus( ResponseStatusFactory.ok( ) );
            result.setNumberResult( notifications.size( ) );

            return Response.status( Response.Status.OK ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }
        else
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_NOTIF )
                    .setMessageKey( SearchResult.ERROR_FIELD_MANDATORY ) );

            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }
    }

    /**
     * Gets the last notifications of a customer, ordered from the most recent to the oldest, with an optional notification type filter and pagination. The number
     * of notifications is capped by the property notificationstore.api.rest.lastNotifications.paginationLimit, also used when no limit is given.
     *
     * @param strCustomerId
     *            the customer id (mandatory)
     * @param strNotificationType
     *            the notification type to filter on, for example MYDASHBOARD (optional)
     * @param strLimitResult
     *            the number of notifications to return (optional, strictly positive integer)
     * @param strOffset
     *            the number of notifications to skip (optional, positive integer, 0 by default)
     * @return the notifications, or a bad request response if a parameter is missing or invalid
     */
    @GET
    @Path( NotificationStoreConstants.PATH_NOTIFICATION + NotificationStoreConstants.PATH_LAST )
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get the last notifications of a customer, paginated, optionally filtered by notification type", response = NotificationResult.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" )
    } )
    public Response getLastNotifications(
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID, value = SwaggerConstants.QUERY_PARAM_CUSTOMER_ID_DESCRIPTION, required = true ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID ) String strCustomerId,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE, value = SwaggerConstants.QUERY_PARAM_NOTIFICATION_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE ) String strNotificationType,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_LIMIT, value = SwaggerConstants.QUERY_PARAM_LIMIT_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_LIMIT ) String strLimitResult,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_OFFSET, value = SwaggerConstants.QUERY_PARAM_OFFSET_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_OFFSET ) String strOffset )
    {
        NotificationResult result = new NotificationResult( );

        if ( StringUtils.isEmpty( strCustomerId ) )
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_DEMAND )
                    .setMessageKey( SearchResult.ERROR_FIELD_MANDATORY ) );

            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }

        // no limit given : the pagination limit applies
        int nLimit = StringUtils.isEmpty( strLimitResult ) ? Integer.MAX_VALUE : NumberUtils.toInt( strLimitResult, -1 );
        if ( nLimit <= 0 )
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_INVALID_LIMIT_FORMAT )
                    .setMessageKey( SearchResult.ERROR_FIELD_WRONG_VALUE ) );

            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }

        int nOffset = StringUtils.isEmpty( strOffset ) ? 0 : NumberUtils.toInt( strOffset, -1 );
        if ( nOffset < 0 )
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_INVALID_OFFSET_FORMAT )
                    .setMessageKey( SearchResult.ERROR_FIELD_WRONG_VALUE ) );

            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }

        EnumNotificationType notificationType = null;
        if ( StringUtils.isNotEmpty( strNotificationType ) )
        {
            notificationType = EnumUtils.getEnum( EnumNotificationType.class, strNotificationType );
            if ( notificationType == null )
            {
                result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_INVALID_NOTIFICATION_TYPE )
                        .setMessageKey( SearchResult.ERROR_FIELD_WRONG_VALUE ) );

                return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
            }
        }

        int nPaginationLimit = AppPropertiesService.getPropertyInt( NotificationStoreConstants.PROPERTY_PAGINATION_LIMIT_LAST_NOTIFICATIONS,
                NotificationStoreConstants.DEFAULT_PAGINATION_LIMIT_LAST_NOTIFICATIONS );
        nLimit = Math.min( nLimit, nPaginationLimit );

        NotificationFilter filter = new NotificationFilter( );
        filter.setCustomerId( strCustomerId );
        if ( notificationType != null )
        {
            filter.getListNotificationType( ).add( notificationType );
        }

        int nTotal = NotificationHome.countByFilter( filter );
        int nPage = nOffset / nLimit + 1;

        result.setNotifications( nOffset < nTotal ? NotificationHome.findByFilter( filter, nLimit, nOffset ) : new ArrayList<>( ) );
        result.setStatus( ResponseStatusFactory.ok( ) );
        result.setNumberResult( nTotal );
        result.setIndex( String.valueOf( nPage ) );
        result.setPaginator( nPage + "/" + Math.max( 1, ( nTotal + nLimit - 1 ) / nLimit ) );

        return Response.status( Response.Status.OK ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
    }

    /**
     * Gets notifications for a list of demands (POST with JSON body)
     *
     * @param strCustomerId
     *            the customer id (query parameter)
     * @param strNotificationType
     *            optional notification type filter (query parameter)
     * @param listDemandPairs
     *            JSON body: list of objects with "demandId" and "demandTypeId" keys
     * @return notifications matching the demands and customer
     */
    @POST
    @Path( NotificationStoreConstants.PATH_NOTIFICATION + NotificationStoreConstants.PATH_LIST )
    @Consumes( MediaType.APPLICATION_JSON )
    @Produces( MediaType.APPLICATION_JSON )
    @ApiOperation( value = "Get notifications for a list of demands", response = NotificationResult.class )
    @ApiResponses( value = {
            @ApiResponse( code = 200, message = "Success" ), @ApiResponse( code = 400, message = "Bad request or missing mandatory parameters" ),
            @ApiResponse( code = 403, message = "Failure" )
    } )
    public Response getNotificationsByDemandList(
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID, value = SwaggerConstants.QUERY_PARAM_CUSTOMER_ID_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_CUSTOMER_ID ) String strCustomerId,
            @ApiParam( name = NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE, value = SwaggerConstants.QUERY_PARAM_NOTIFICATION_TYPE_DESCRIPTION ) @QueryParam( NotificationStoreConstants.QUERY_PARAM_NOTIFICATION_TYPE ) String strNotificationType,
            @ApiParam( name = "demandList", value = SwaggerConstants.QUERY_PARAM_LIST_IDS_DEMAND_DESCRIPTION ) List<Map<String, String>> listDemandPairs )
    {
        NotificationResult result = new NotificationResult( );

        if ( StringUtils.isEmpty( strCustomerId ) || listDemandPairs == null || listDemandPairs.isEmpty( ) )
        {
            result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_NOTIF )
                    .setMessageKey( SearchResult.ERROR_FIELD_MANDATORY ) );
            return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
        }

        // Validate that each entry contains the required keys
        for ( Map<String, String> pair : listDemandPairs )
        {
            if ( !pair.containsKey( "demandId" ) || !pair.containsKey( "demandTypeId" ) )
            {
                result.setStatus( ResponseStatusFactory.badRequest( ).setMessage( NotificationStoreConstants.MESSAGE_ERROR_NOTIF )
                        .setMessageKey( SearchResult.ERROR_FIELD_MANDATORY ) );
                return Response.status( Response.Status.BAD_REQUEST ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
            }
        }

        NotificationFilter filter = new NotificationFilter( );
        if ( StringUtils.isNotEmpty( strNotificationType ) )
        {
            filter.getListNotificationType( ).add( EnumNotificationType.valueOf( strNotificationType ) );
        }

        List<Notification> notifications = NotificationHome.getByDemandListAndCustomerId( listDemandPairs, strCustomerId, filter );

        result.setNotifications( notifications );
        result.setStatus( ResponseStatusFactory.ok( ) );
        result.setNumberResult( notifications.size( ) );

        return Response.status( Response.Status.OK ).entity( NotificationStoreUtils.convertToJsonString( result ) ).build( );
    }

    /**
     * Gets list of notification types
     *
     * @return list of notification types
     */
    @GET
    @Path( NotificationStoreConstants.PATH_NOTIFICATION + NotificationStoreConstants.PATH_TYPE_NOTIFICATION )
    @Produces( MediaType.APPLICATION_JSON )
    public Response getNotificationTypes( )
    {
        String strResult = NotificationStoreUtils.convertToJsonString( EnumNotificationType.values( ) );
        return Response.ok( strResult ).build( );
    }

    /**
     *
     */
    @PUT
    @Path( NotificationStoreConstants.PATH_NOTIFICATION + NotificationStoreConstants.PATH_REASSIGN )
    @Produces( MediaType.APPLICATION_JSON )
    public Response reassignDemandsAndNotifications( String strJson )
    {
        return NotificationService.instance( ).reassignNotifications( strJson );
    }

}
