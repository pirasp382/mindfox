package lu.mindfox.resources;

import java.time.LocalDateTime;

import io.vertx.core.http.HttpServerRequest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lu.mindfox.dto.LoginInputDto;
import lu.mindfox.dto.NewRefreshTokenDto;
import lu.mindfox.dto.RefreshTokenDto;
import lu.mindfox.dto.RegisterDto;
import lu.mindfox.dto.UserDto;
import lu.mindfox.entity.RefreshTokenEntity;
import lu.mindfox.entity.UserEntity;
import lu.mindfox.mapper.UserMapper;
import lu.mindfox.repositories.RefreshTokenRepository;
import lu.mindfox.repositories.UserRepository;
import lu.mindfox.services.validation.LoginValidation;
import lu.mindfox.services.validation.RefreshTokenValidation;
import lu.mindfox.services.validation.RegistrationValidation;
import lu.mindfox.util.Hasher;
import lu.mindfox.util.TokenManager;

@Path("/user")
public class UserResource {

    @Inject
    HttpServerRequest request;

    @Inject
    TokenManager tokenManager;

    @Path("/hello")
    @GET
    public Response hello() {
        return Response.ok("hello").build();
    }

    @Path("/refresh")
    @POST
    @Transactional
    public Response refresh(final RefreshTokenDto token) {
        final var hahedToken = Hasher.hashValue(token.getToken());
        final var tokenEntityOptional = RefreshTokenRepository.getRefreshTokenByValue(hahedToken);
        final var errorlist = RefreshTokenValidation.valdiate(tokenEntityOptional);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST)
                    .entity(errorlist)
                    .build();
        }
        final var tokenEntity = tokenEntityOptional.get();
        final var user = tokenEntity.getUser();
        RefreshTokenRepository.invokeAllUserRefreshToken(user);
        final var accessToken = TokenManager.createToken(user);
        final var newRefreshToken = TokenManager.createRefreshToken();
        final var hashedNewRefreshToken = Hasher.hashValue(newRefreshToken);
        final var newRefreshTokenEntity = RefreshTokenEntity.builder()
                .token(hashedNewRefreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(14))
                .build();
        newRefreshTokenEntity.persist();
        final var newTokenDto = NewRefreshTokenDto.builder()
                .accessToken(accessToken)
                .refreshToken(newRefreshToken)
                .build();
        return Response.ok(newTokenDto).build();
    }

    @Path("/register")
    @POST
    @Transactional
    public Response register(final RegisterDto registerDto) {
        final var errorlist = RegistrationValidation.validate(registerDto);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST)
                    .entity(errorlist)
                    .build();
        }
        final UserEntity user = UserMapper.mapToUser(registerDto);
        user.persist();
        final String token = TokenManager.createToken(user);
        final String refreshToken = TokenManager.createRefreshToken();
        final UserDto userDto = UserMapper.mapToUserDto(user, token, refreshToken);
        return Response.ok(userDto).build();
    }

    @Path("/login")
    @POST
    @Transactional
    public Response login(final LoginInputDto loginInputDto) {
        final var errorlist = LoginValidation.validate(loginInputDto);
        if (!errorlist.isEmpty()) {
            return Response.status(Status.BAD_REQUEST)
                    .entity(errorlist)
                    .build();
        }
        final var user = UserRepository.getUserByUsername(loginInputDto.getUsername());
        user.setLastLogin(LocalDateTime.now());
        user.setLastLoginIp(request.remoteAddress().host());
        final var token = TokenManager.createToken(user);
        final var refreshToken = TokenManager.createRefreshToken();
        final var hashedRefreshToken = Hasher.hashValue(refreshToken);
        final var refreshTokenEntity = RefreshTokenEntity.builder()
                .token(hashedRefreshToken)
                .user(user)
                .expiresAt(LocalDateTime.now().plusDays(14))
                .build();
        RefreshTokenRepository.invokeAllUserRefreshToken(user);
        refreshTokenEntity.persist();
        return Response.ok(UserMapper.mapToUserDto(user, token, refreshToken))
                .build();
    }

}
