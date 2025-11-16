import bind.Controller;
import bind.PathParam;
import bind.RequestMapping;
import common.HttpMethod;
import http.response.HttpResponse;
import http.request.HttpRequest;

@Controller("/users")
public class UserController {

    @RequestMapping(path = "/getUsers")
    public HttpResponse getUsers() {
        String users = "Yura, Ivan";
        return HttpResponse.ok(users.getBytes(), "text/plain");
    }

    @RequestMapping(path = "/createUser", method = HttpMethod.POST)
    public HttpResponse createUser(HttpRequest request) {
        return HttpResponse.ok(request.getBody().getBytes(),  "text/plain");
    }

    @RequestMapping(path = "/deleteUser/{id}", method = HttpMethod.DELETE)
    public HttpResponse deleteUser(@PathParam("id") String id) {
        System.out.println("delete user: " + id);
        return HttpResponse.ok("".getBytes(),  "text/plain");
    }

    @RequestMapping(path = "/user/{id}/roles/{roleId}")
    public HttpResponse userRoles(@PathParam("id") String id, @PathParam("roleId") String roleId) {
        System.out.println("user roles: " + roleId);
        System.out.println("user: " + id);
        return HttpResponse.ok("".getBytes(),   "text/plain");
    }
}
