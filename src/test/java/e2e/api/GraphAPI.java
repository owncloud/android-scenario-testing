/**
 * ownCloud Android Scenario Tests
 *
 * @author Jesús Recio Rincón (@jesmrec)
 */

package e2e.api;

import org.json.JSONArray;
import org.json.JSONObject;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import e2e.model.OCFile;
import e2e.model.OCSpace;
import e2e.model.OCSpaceLink;
import e2e.model.OCSpaceMember;
import e2e.model.OCSpacePermission;
import e2e.support.date.DateUtils;
import e2e.support.log.Log;
import e2e.support.parser.FileSAXHandler;
import e2e.support.parser.OCMemberJSONHandler;
import e2e.support.parser.OCUserJSONHandler;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GraphAPI extends CommonAPI {

    private final String graphPath = "/graph/v1.0/";
    private final String drives = "drives/";
    private final String myDrives = "me/drives/";
    private final String members = "/graph/v1beta1/drives/";
    private final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    public GraphAPI() throws IOException {
        super();
    }

    public void createSpace(String name, String description, String userName) throws IOException {
        Log.log(Level.FINE, "CREATE SPACE: " + name + " " + description);
        String url = urlServer + graphPath + drives;
        Log.log(Level.FINE, "URL: " + url);
        Request request = postRequest(url, createBodySpace(name, description), userName);
        Response response = httpClient.newCall(request).execute();
        Log.log(Level.FINE, "Response Code: " + response.code());
        Log.log(Level.FINE, "Response Body: " + response.body().string());
        response.close();
    }

    public OCSpace getPersonal() throws IOException {
        Log.log(Level.FINE, "Get personal space");
        String url = urlServer + graphPath + myDrives;
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        String json = response.body().string();
        OCSpace personal = new OCSpace();
        JSONObject obj = new JSONObject(json);
        JSONArray value = obj.getJSONArray("value");
        for (int i = 0; i < value.length(); i++) {
            JSONObject jsonObject = value.getJSONObject(i);
            String type = jsonObject.getString("driveType");
            if (type.equals("personal")) { //Just for user created spaces
                personal.setType(jsonObject.getString("driveType"));
                personal.setId(jsonObject.getString("id"));
                personal.setName(jsonObject.getString("name"));
                Log.log(Level.FINE, "Space id returned: " +
                        personal.getId() + " " + personal.getName());
            }
        }
        response.close();
        return personal;
    }

    private RequestBody createBodySpace(String name, String description) {
        Log.log(Level.FINE, "BODY SPACE: Name: " + name + " . Description: " + description);
        String json = "{\"name\":\"" + name + " \",\"driveType\":\"project\", \"description\":\"" + description + " \"}";
        RequestBody body = RequestBody.create(JSON, json);
        return body;
    }

    public List<OCSpace> getMySpaces() throws IOException {
        Log.log(Level.FINE, "GET my SPACES");
        String url = urlServer + graphPath + myDrives;
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        return getSpacesFromResponse(response);
    }

    public List<OCSpace> getSpacesFromUser(String userName) throws IOException {
        Log.log(Level.FINE, "GET SPACES of user: " + userName);
        String url = urlServer + graphPath + myDrives;
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url, userName);
        Response response = httpClient.newCall(request).execute();
        return getShareSpaceFromResponse(response);
    }

    //User "alice" by default
    public void removeSpacesOfUser() throws IOException {
        Log.log(Level.FINE, "REMOVE custom SPACES of: " + user);
        List<OCSpace> spacesOfUser = getMySpaces();
        for (OCSpace space : spacesOfUser) {
            String url = urlServer + graphPath + drives + space.getId();
            Log.log(Level.FINE, "URL remove space: " + url);
            //First, disable
            Request requestDisable = deleteRequest(url, "Alice");
            httpClient.newCall(requestDisable).execute();
            //Then, delete
            Request requestDelete = deleteSpaceRequest(url);
            httpClient.newCall(requestDelete).execute();
        }
    }

    public void disableSpace(String name, String description) throws IOException {
        Log.log(Level.FINE, "DISABLE SPACE: " + name + " " + description);
        String spaceId = getSpaceIdFromNameAndDescription(name, description);
        String url = urlServer + graphPath + drives + spaceId;
        Log.log(Level.FINE, "URL: " + url);
        Request request = deleteRequest(url, "Alice");
        Response response = httpClient.newCall(request).execute();
        Log.log(Level.FINE, "Response Code: " + response.code());
        Log.log(Level.FINE, "Response Body: " + response.body().string());
        response.close();
    }

    private Request deleteSpaceRequest(String url) {
        Request request = new Request.Builder()
                .url(url)
                .addHeader("OCS-APIREQUEST", "true")
                .addHeader("User-Agent", userAgent)
                .addHeader("Authorization", "Basic " + credentialsB64)
                .addHeader("Host", host)
                .addHeader("Purge", "T")
                .delete()
                .build();
        return request;
    }

    public String getSpaceIdFromNameAndDescription(String name, String description) throws IOException {
        Log.log(Level.FINE, "Look for space ID or null: " + name + " " + description);
        List<OCSpace> mySpaces = getMySpaces();
        for (OCSpace space : mySpaces) {
            if (space.getName().trim().equals(name) &&
                    space.getDescription().trim().equals(description)) {
                Log.log(Level.FINE, "FOUND: ID of space: " + space.getId() + " " + space.getName());
                return space.getId();
            }
        }
        return null;
    }

    public String getSpaceIdFromName(String name) throws IOException {
        Log.log(Level.FINE, "Look for space ID or null: " + name);
        List<OCSpace> mySpaces = getMySpaces();
        for (OCSpace space : mySpaces) {
            if (space.getName().trim().equals(name)) {
                Log.log(Level.FINE, "FOUND: ID of space: " + space.getId() + " " + space.getName());
                return space.getId();
            }
        }
        return null;
    }

    public String getSpaceIdFromName(String name, String userName) throws IOException {
        Log.log(Level.FINE, "Look for space ID or null: " + name);
        List<OCSpace> mySpaces = getSpacesFromUser(userName);
        Log.log(Level.FINE, "Spaces found for user " + userName + ": " + mySpaces.size());
        for (OCSpace space : mySpaces) {
            Log.log(Level.FINE, "Checking space: " + space.getName() + " ID: " + space.getId());
            if (space.getName().trim().equals(name)) {
                Log.log(Level.FINE, "FOUND: ID of space: " + space.getId() + " " + space.getName());
                return space.getId();
            } else {
                Log.log(Level.FINE, "NOT FOUND: ID of space: " + space.getId() + " " + space.getName());
            }
        }
        return null;
    }

    public OCSpaceMember getMemberOfSpace(String spaceName, String userName) throws IOException {
        Log.log(Level.FINE, "Get member of space: " + spaceName + " user: " + userName);
        String spaceId = getSpaceIdFromName(spaceName);
        String url = urlServer + members + spaceId + "/root/permissions";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        List<OCSpaceMember> spaceMembers =  OCMemberJSONHandler.parseMembers(response.body().string());
        for (OCSpaceMember member : spaceMembers){
            Log.log(Level.FINE, "Checking " + member.getDisplayName());
            if (member.getDisplayName().equals(userName)) {
                response.close();
                return member;
            }
        }
        response.close();
        return null;
    }

    public OCSpaceLink getLinkOfSpace(String spaceName, String linkName) throws IOException {
        Log.log(Level.FINE, "Get links of space: " + spaceName);
        String spaceId = getSpaceIdFromName(spaceName);
        String url = urlServer + members + spaceId + "/root/permissions";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        List<OCSpaceLink> spaceLinks =  OCMemberJSONHandler.parseLinks(response.body().string());
        Log.log(Level.FINE, "Links found: " + spaceLinks.size());
        for (OCSpaceLink link : spaceLinks){
            Log.log(Level.FINE, "Checking " + link.getLinkName());
            if (link.getLinkName().equals(linkName)) {
                Log.log(Level.FINE, "Link found!!: " + link.getLinkName() + " " + link.getPermission());
                response.close();
                return link;
            }
        }
        Log.log(Level.FINE, "Link not found!!");
        response.close();
        return null;
    }

    public OCSpaceLink getLinkForItem(String itemName, String linkName)
            throws IOException, SAXException, ParserConfigurationException {
        Log.log(Level.FINE, "Get link: " + linkName + " for item: " + itemName);
        String driveId = personalSpaces.get("Alice");
        String itemId = getItemId(driveId, itemName, "Alice");
        String url = urlServer + members + driveId + "/items/" + itemId + "/permissions";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        List<OCSpaceLink> links = OCMemberJSONHandler.parseLinks(response.body().string());
        Log.log(Level.FINE, "Links found: " + links.size());
        for (OCSpaceLink link : links) {
            Log.log(Level.FINE, "Checking " + link.getLinkName());
            if (link.getLinkName().equals(linkName)) {
                Log.log(Level.FINE, "Link found!!: " + link.getLinkName() + " " + link.getPermission());
                response.close();
                return link;
            }
        }
        Log.log(Level.FINE, "Link not found!!");
        response.close();
        return null;
    }

    private OCSpaceMember getUserIdFromName(String userName) throws IOException {
        Log.log(Level.FINE, "Get OCMember from name: " + userName);
        String url = urlServer + graphPath + "users?%24search=%22" + userName + "%22&%24orderby=displayName";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        OCSpaceMember member = OCUserJSONHandler.parse(response.body().string());
        response.close();
        return member;
    }

    private String getPermissionId(String spaceId, String permissionName) throws IOException {
        Log.log(Level.FINE, "Get id of permission: " + permissionName);
        String url = urlServer + members + spaceId + "/root/permissions";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url);
        Response response = httpClient.newCall(request).execute();
        List<OCSpacePermission> spacePermissions =  OCMemberJSONHandler.parsePermissions(response.body().string());
        for (OCSpacePermission permission : spacePermissions){
            if (permission.getPermissionName().contains(permissionName)) {
                Log.log(Level.FINE, "Found Permission: " + permission.getPermissionName() + " :" + permission.getPermissionId());
                response.close();
                return permission.getPermissionId();
            }
        }
        response.close();
        return "";
    }

    public void addMemberToSpace(String spaceName, String userName, String permission
            , String expirationDate) throws IOException {
        Log.log(Level.FINE, "Add user: " + userName + " to space: " + spaceName
                + " with permission "  + permission + " and expiration: " + expirationDate);
        String spaceId = getSpaceIdFromName(spaceName);
        String permissionId = getPermissionId(spaceId, permission);
        String userId = getUserIdFromName(userName).getId();
        boolean hasExpiration = expirationDate != null && !expirationDate.trim().isEmpty();
        String url = urlServer + members + spaceId + "/root/invite";
        Log.log(Level.FINE, "URL: " + url);
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        if (hasExpiration) {
            String expirationFormatted = DateUtils.daysToUTCForExpiration(expirationDate);
            Log.log(Level.FINE, "Formatted date: " + expirationFormatted);
            jsonBuilder.append("\"expirationDateTime\": \"")
                .append(expirationFormatted)
                .append("\",");
        }
        jsonBuilder.append("\"recipients\": [")
            .append("  {")
            .append("    \"@libre.graph.recipient.type\": \"user\",")
            .append("    \"objectId\": \"").append(userId).append("\"")
            .append("  }")
            .append("],")
            .append("\"roles\": [")
            .append("  \"").append(permissionId).append("\"")
            .append("]")
            .append("}");
        String json = jsonBuilder.toString();
        Log.log(Level.FINE, "Body: " + json);
        RequestBody body = RequestBody.create(JSON, json);
        Request request = postRequest(url, body, "Alice");
        Response response = httpClient.newCall(request).execute();
        Log.log(Level.FINE, "Response Code: " + response.code());
        Log.log(Level.FINE, "Response Body: " + response.body().string());
        response.close();
    }

    public void addLinkToSpace(String spaceName, String linkName, String permission, String expirationDate)
            throws IOException {
        Log.log(Level.FINE, "Add link: " + linkName + " to space: " + spaceName
                + " with permission "  + permission + " and expiration: " + expirationDate);
        String spaceId = getSpaceIdFromName(spaceName);
        String permissionName = getPermissionName(permission);
        boolean hasExpiration = expirationDate != null && !expirationDate.trim().isEmpty();
        String url = urlServer + members + spaceId + "/root/createLink";
        Log.log(Level.FINE, "URL: " + url);
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        if (hasExpiration) {
            String expirationFormatted = DateUtils.daysToUTCForExpiration(expirationDate);
            Log.log(Level.FINE, "Formatted date: " + expirationFormatted);
            jsonBuilder.append("\"expirationDateTime\": \"")
                    .append(expirationFormatted)
                    .append("\",");
        }
        jsonBuilder.append("\"displayName\":\"").append(linkName).append("\",")
                .append("\"type\":\"").append(permissionName).append("\",")
                .append("\"password\":\"").append("aa55AA..").append("\"")
                .append("}");
        String json = jsonBuilder.toString();
        Log.log(Level.FINE, "Body: " + json);
        RequestBody body = RequestBody.create(JSON, json);
        Request request = postRequest(url, body, "Alice");
        Response response = httpClient.newCall(request).execute();
        Log.log(Level.FINE, "Response Code: " + response.code());
        Log.log(Level.FINE, "Response Body: " + response.body().string());
        response.close();
    }

    public void createPublicLinkForItem(String sharingUser, String itemName, String linkName,
            String permission, String password, String expirationDays)
            throws IOException, SAXException, ParserConfigurationException {
        Log.log(Level.FINE, "Create public link for item: " + itemName + " Name: " + linkName
                + " Permission: " + permission + " Expiration: " + expirationDays);
        String driveId = personalSpaces.get(sharingUser);
        String itemId = getItemId(driveId, itemName, sharingUser);
        String permissionName = getPermissionName(permission);
        boolean hasExpiration = expirationDays != null && !expirationDays.trim().isEmpty();
        String url = urlServer + members + driveId + "/items/" + itemId + "/createLink";
        Log.log(Level.FINE, "URL: " + url);
        StringBuilder jsonBuilder = new StringBuilder("{");
        if (hasExpiration) {
            String expirationFormatted = DateUtils.daysToUTCForExpiration(expirationDays);
            Log.log(Level.FINE, "Formatted date: " + expirationFormatted);
            jsonBuilder.append("\"expirationDateTime\": \"")
                    .append(expirationFormatted)
                    .append("\",");
        }
        if (linkName != null && !linkName.trim().isEmpty()) {
            jsonBuilder.append("\"displayName\":\"").append(linkName).append("\",");
        }
        jsonBuilder.append("\"type\":\"").append(permissionName).append("\",")
                .append("\"password\":\"").append(password).append("\"")
                .append("}");
        String json = jsonBuilder.toString();
        Log.log(Level.FINE, "Body: " + json);
        RequestBody body = RequestBody.create(JSON, json);
        Request request = postRequest(url, body, sharingUser);
        Response response = httpClient.newCall(request).execute();
        Log.log(Level.FINE, "Response Code: " + response.code());
        Log.log(Level.FINE, "Response Body: " + response.body().string());
        response.close();
    }

    private String getPermissionName(String permission) {
        return switch (permission) {
            case "Can view" -> "view";
            case "Can edit" -> "edit";
            case "Secret file drop" -> "createOnly";
            default -> "view";
        };
    }

    //Move to parser space
    private List<OCSpace> getSpacesFromResponse(Response httpResponse) throws IOException {
        String json = httpResponse.body().string();
        ArrayList<OCSpace> spaces = new ArrayList<>();
        JSONObject obj = new JSONObject(json);
        JSONArray value = obj.getJSONArray("value");
        for (int i = 0; i < value.length(); i++) {
            JSONObject jsonObject = value.getJSONObject(i);
            String type = jsonObject.getString("driveType");
            if (type.equals("project")) { //Just for user created spaces
                OCSpace space = parseBaseSpace(jsonObject);
                JSONObject owner = jsonObject.getJSONObject("owner");
                JSONObject user = owner.getJSONObject("user");
                space.setOwner(user.getString("id"));
                JSONObject quota = jsonObject.getJSONObject("quota");
                space.setQuota(quota.getLong("total"));
                spaces.add(space);
                Log.log(Level.FINE, "Space id returned: " + space.getId() + " " + space.getName());
            }
        }
        return spaces;
    }

    private List<OCSpace> getShareSpaceFromResponse(Response httpResponse) throws IOException {
        String json = httpResponse.body().string();
        ArrayList<OCSpace> spaces = new ArrayList<>();
        JSONObject obj = new JSONObject(json);
        JSONArray value = obj.getJSONArray("value");
        for (int i = 0; i < value.length(); i++) {
            JSONObject jsonObject = value.getJSONObject(i);
            String type = jsonObject.getString("driveType");
            Log.log(Level.FINE, "type: " + type);
            if (type.equals("mountpoint")) { //Just for mountpoints
                spaces.add(parseBaseSpace(jsonObject));
                Log.log(Level.FINE, "Space id returned: " + spaces.get(spaces.size() - 1).getId());
            }
        }
        Log.log(Level.FINE, "Spaces returned: " + spaces.size());
        return spaces;
    }

    private OCSpace parseBaseSpace(JSONObject jsonObject) {
        OCSpace space = new OCSpace();
        space.setType(jsonObject.getString("driveType"));
        space.setId(jsonObject.getString("id"));
        space.setName(jsonObject.getString("name"));
        space.setDescription(jsonObject.optString("description", ""));
        return space;
    }

    public boolean isSharedWithMe(String itemName, String userName) throws IOException {
        Log.log(Level.FINE, "Check if item " + itemName + " is shared with user: " + userName);
        String sharedSpaceId = getSpaceIdFromName(itemName, userName);
        if (sharedSpaceId == null) {
            return false;
        }
        Log.log(Level.FINE, "Space shared with user: " + userName + "ID: " + sharedSpaceId);
        return true;
    }

    public void createShare(String sharingUser, String itemName, String sharee, String shareeType,
            String permission, String expirationDate) throws IOException, SAXException, ParserConfigurationException {
        Log.log(Level.FINE, "Create NG share. Item: " + itemName + " - Sharee: " + sharee
                + " (" + shareeType + ") - Permission: " + permission + " - Expiration: " + expirationDate);
        String driveId = personalSpaces.get(sharingUser);
        String itemId = getItemId(driveId, itemName, sharingUser);
        String shareeId = "group".equalsIgnoreCase(shareeType) ? getGroupId(sharee) : getUserIdFromName(sharee).getId();
        String roleId = mapPermissionToRoleId(permission);
        boolean hasExpiration = expirationDate != null && !expirationDate.trim().isEmpty();
        String url = urlServer + members + driveId + "/items/" + itemId + "/invite";
        Log.log(Level.FINE, "URL: " + url);
        StringBuilder jsonBuilder = new StringBuilder("{");
        if (hasExpiration) {
            String expFormatted = DateUtils.daysToUTCForExpiration(expirationDate);
            Log.log(Level.FINE, "Formatted expiration: " + expFormatted);
            jsonBuilder.append("\"expirationDateTime\": \"").append(expFormatted).append("\",");
        }
        jsonBuilder.append("\"recipients\": [{")
                   .append("\"@libre.graph.recipient.type\": \"").append(shareeType.toLowerCase()).append("\",")
                   .append("\"objectId\": \"").append(shareeId).append("\"")
                   .append("}],")
                   .append("\"roles\": [\"").append(roleId).append("\"]")
                   .append("}");
        String json = jsonBuilder.toString();
        Log.log(Level.FINE, "Body: " + json);
        RequestBody body = RequestBody.create(JSON, json);
        Request request = postRequest(url, body, sharingUser);
        Response response = httpClient.newCall(request).execute();
        int code = response.code();
        String responseBody = response.body() != null ? response.body().string() : "";
        response.close();
        Log.log(Level.FINE, "Response Code: " + code);
        Log.log(Level.FINE, "Response Body: " + responseBody);
        if (!response.isSuccessful()) {
            throw new IOException("createShare failed (HTTP " + code + "): " + responseBody);
        }
    }

    private String getItemId(String driveId, String itemName, String sharingUser) throws IOException, SAXException, ParserConfigurationException {
        Log.log(Level.FINE, "Get item ID for: " + itemName + " in drive: " + driveId);
        String url = urlServer + spacesEndpoint + driveId + "/" + itemName;
        Log.log(Level.FINE, "URL: " + url);
        RequestBody body = RequestBody.create(MediaType.parse("application/xml; charset=utf-8"), basicPropfindBody);
        Request request = davRequest(url, "PROPFIND", body, sharingUser);
        Response response = httpClient.newCall(request).execute();
        String xml = response.body() != null ? response.body().string() : "";
        response.close();
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser parser = factory.newSAXParser();
        FileSAXHandler handler = new FileSAXHandler();
        parser.parse(new InputSource(new StringReader(xml)), handler);
        return handler.getListFiles().stream()
                .filter(f -> itemName.equals(f.getName()))
                .map(OCFile::getOcId)
                .filter(id -> id != null && !id.isEmpty())
                .findFirst()
                .orElseThrow(() -> new IOException("Item not found or missing oc:id: " + itemName));
    }

    private String getGroupId(String groupName) throws IOException {
        Log.log(Level.FINE, "Get group ID for: " + groupName);
        String url = urlServer + graphPath + "groups?%24search=%22" + groupName + "%22&%24orderby=displayName";
        Log.log(Level.FINE, "URL: " + url);
        Request request = getRequest(url, "Alice");
        Response response = httpClient.newCall(request).execute();
        int code = response.code();
        String json = response.body() != null ? response.body().string() : "";
        response.close();
        Log.log(Level.FINE, "Response Code: " + code);
        Log.log(Level.FINE, "Response Body: " + json);
        JSONArray value = new JSONObject(json).getJSONArray("value");
        return value.getJSONObject(0).getString("id");
    }

    private String mapPermissionToRoleId(String permission) {
        return switch (permission) {
            case "Can edit", "Editor" -> "1c996275-f1c9-4e71-abdf-a42f6495e960";
            case "Can edit with trashbin" -> "fb6c3e19-e378-47e5-b277-9732f9de6e21";
            default -> "b1e2218d-eef8-4d4c-b82d-0f1a1b48f3b5"; // Can view / Viewer
        };
    }
}
