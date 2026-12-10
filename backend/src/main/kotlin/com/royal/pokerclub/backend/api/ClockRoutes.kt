package com.royal.pokerclub.backend.api

import com.royal.pokerclub.backend.auth.SupabaseAdminAuthorizer
import com.royal.pokerclub.backend.clock.ClockCommandRequest
import com.royal.pokerclub.backend.clock.ClockConflict
import com.royal.pokerclub.backend.clock.ClockErrorResponse
import com.royal.pokerclub.backend.clock.ClockStore
import com.royal.pokerclub.backend.clock.SaveClockConfigurationRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.clockRoutes(store: ClockStore, authorizer: SupabaseAdminAuthorizer) {
    get("/clock") {
        call.respondText(clockPage, ContentType.Text.Html)
    }

    route("/api/clock") {
        post("/session") {
            val accessToken = call.bearerToken()
            if (accessToken.isNullOrBlank()) {
                call.respond(HttpStatusCode.Forbidden, ClockErrorResponse("admin_authentication_required"))
            } else {
                try {
                    if (authorizer.isAdmin(accessToken)) call.respond(store.issueAdminSession())
                    else call.respond(HttpStatusCode.Forbidden, ClockErrorResponse("admin_authentication_required"))
                } catch (_: Exception) {
                    call.respond(HttpStatusCode.ServiceUnavailable, ClockErrorResponse("supabase_auth_unavailable"))
                }
            }
        }

        get("/state") {
            val token = call.bearerToken()
            if (token.isNullOrBlank() || !store.isAdminSession(token)) {
                call.respond(HttpStatusCode.Unauthorized, ClockErrorResponse("admin_session_required"))
            } else {
                call.respond(store.snapshot())
            }
        }

        put("/configuration") {
            val token = call.bearerToken()
            if (token.isNullOrBlank() || !store.isAdminSession(token)) {
                call.respond(HttpStatusCode.Unauthorized, ClockErrorResponse("admin_session_required"))
            } else {
                runCatching { store.saveConfiguration(call.receive<SaveClockConfigurationRequest>()) }
                    .onSuccess { call.respond(it) }
                    .onFailure { call.respondFailure(it) }
            }
        }

        post("/commands") {
            val token = call.bearerToken()
            if (token.isNullOrBlank() || !store.isAdminSession(token)) {
                call.respond(HttpStatusCode.Unauthorized, ClockErrorResponse("admin_session_required"))
            } else {
                runCatching { store.execute(call.receive<ClockCommandRequest>()) }
                    .onSuccess { call.respond(it) }
                    .onFailure { call.respondFailure(it) }
            }
        }

        post("/viewer-token") {
            val token = call.bearerToken()
            if (token.isNullOrBlank() || !store.isAdminSession(token)) {
                call.respond(HttpStatusCode.Unauthorized, ClockErrorResponse("admin_session_required"))
            } else {
                runCatching { store.issueViewerToken(token) }
                    .onSuccess { call.respond(it) }
                    .onFailure { call.respondFailure(it) }
            }
        }

        get("/public-state") {
            val token = call.bearerToken()
            if (token.isNullOrBlank() || !store.isViewerToken(token)) {
                call.respond(HttpStatusCode.Unauthorized, ClockErrorResponse("viewer_token_required"))
            } else {
                call.respond(store.snapshot())
            }
        }
    }
}

private fun io.ktor.server.application.ApplicationCall.bearerToken(): String? =
    request.headers["Authorization"]?.takeIf { it.startsWith("Bearer ", true) }?.substringAfter(' ')

private suspend fun io.ktor.server.application.ApplicationCall.respondFailure(error: Throwable) {
    when (error) {
        is ClockConflict -> respond(HttpStatusCode.Conflict, ClockErrorResponse(error.message ?: "clock_conflict", error.currentVersion))
        is IllegalArgumentException -> respond(HttpStatusCode.BadRequest, ClockErrorResponse(error.message ?: "invalid_request"))
        else -> respond(HttpStatusCode.InternalServerError, ClockErrorResponse("clock_operation_failed"))
    }
}

private val clockPage = """
<!doctype html>
<html lang="ru">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><meta name="theme-color" content="#171411">
<title>ROYAL — Покерные часы</title>
<style>
:root{color-scheme:dark;--bg:#171411;--panel:#211d18;--line:#806238;--gold:#d8b66a;--champ:#f3e8d2;--muted:#b7aa94}*{box-sizing:border-box}body{margin:0;min-height:100vh;background:radial-gradient(ellipse at 50% -20%,#33271a 0,transparent 58%),var(--bg);color:var(--champ);font-family:Arial,sans-serif;display:grid;place-items:center;padding:24px}.wrap{width:min(1200px,100%);text-align:center}.brand{color:var(--gold);letter-spacing:.28em;font-size:clamp(16px,2vw,24px)}.status{margin:14px auto 28px;color:var(--muted);font-size:14px}.card{border:1px solid var(--line);border-radius:24px;background:linear-gradient(145deg,#29221a,#1d1a16);padding:clamp(24px,5vw,64px);box-shadow:0 20px 70px #0005}.title{font-size:clamp(22px,3vw,38px);font-weight:500;margin:0 0 34px}.timer{font-variant-numeric:tabular-nums;font-size:clamp(72px,18vw,200px);line-height:1;color:var(--gold);font-weight:600;letter-spacing:.04em}.level{margin-top:22px;font-size:clamp(20px,4vw,36px)}.blinds{display:flex;justify-content:center;gap:clamp(22px,7vw,100px);margin-top:30px}.blind-label{font-size:13px;color:var(--muted);letter-spacing:.13em;text-transform:uppercase}.blind-value{font-size:clamp(24px,5vw,48px);margin-top:8px}.next{margin-top:36px;padding-top:24px;border-top:1px solid #80623866;color:var(--muted);font-size:clamp(15px,2vw,20px)}.tools{margin-top:22px}.tools input{width:min(390px,75vw);padding:12px 14px;border:1px solid var(--line);border-radius:10px;background:var(--panel);color:var(--champ)}button{padding:12px 18px;border:1px solid var(--gold);border-radius:10px;background:#d8b66a;color:#211a10;font-weight:700;cursor:pointer;margin:8px}.error{color:#e8a18e}.empty{color:var(--muted);padding:60px 10px}.hidden{display:none!important}
</style>
</head>
<body><main class="wrap"><div class="brand">ROYAL · ПОКЕРНЫЕ ЧАСЫ</div><div id="status" class="status">Введите токен экрана, созданный в приложении</div><section id="card" class="card hidden"><h1 id="title" class="title">Ожидание структуры турнира</h1><div id="timer" class="timer">00:00</div><div id="level" class="level">Уровень —</div><div class="blinds"><div><div class="blind-label">SB</div><div id="sb" class="blind-value">—</div></div><div><div class="blind-label">BB</div><div id="bb" class="blind-value">—</div></div><div><div class="blind-label">Анте</div><div id="ante" class="blind-value">—</div></div></div><div id="next" class="next">Следующий уровень —</div></section><div class="tools"><input id="token" type="password" autocomplete="off" placeholder="Токен просмотра"><button id="connect">Подключить экран</button><button id="fullscreen">Полный экран</button></div><div id="empty" class="empty">Покерные часы появятся после публикации структуры администратором.</div></main>
<script>
const $=id=>document.getElementById(id);let token=sessionStorage.getItem('royal_clock_viewer')||'';if(token)$('token').value=token;let snapshot=null;function remaining(s){if(!s)return 0;return s.running&&s.deadlineEpochMillis?Math.max(0,s.deadlineEpochMillis-Date.now()):s.pausedRemainingMillis}function fmt(ms){const n=Math.ceil(ms/1000);return String(Math.floor(n/60)).padStart(2,'0')+':'+String(n%60).padStart(2,'0')}function render(){if(!snapshot)return;const c=snapshot.configuration;if(!c||!c.levels.length){$('empty').classList.remove('hidden');$('card').classList.add('hidden');return}$('empty').classList.add('hidden');$('card').classList.remove('hidden');const i=Math.min(snapshot.currentIndex,c.levels.length-1),l=c.levels[i],n=c.levels[i+1];$('title').textContent=c.tournamentTitle;$('timer').textContent=fmt(remaining(snapshot));$('level').textContent=(l.isBreak?'Перерыв':'Уровень '+(i+1));$('sb').textContent=l.isBreak?'—':l.smallBlind.toLocaleString('ru-RU');$('bb').textContent=l.isBreak?'—':l.bigBlind.toLocaleString('ru-RU');$('ante').textContent=l.isBreak?'—':l.ante.toLocaleString('ru-RU');$('next').textContent=n?'Следующий уровень: '+(n.isBreak?'Перерыв':'SB '+n.smallBlind+' · BB '+n.bigBlind+' · анте '+n.ante):'Последний уровень'}async function refresh(){try{const r=await fetch('/api/clock/public-state',{headers:{Authorization:'Bearer '+token},cache:'no-store'});if(!r.ok)throw Error(r.status===401?'Токен недействителен или истёк':'HTTP '+r.status);snapshot=await r.json();$('status').textContent='Соединение установлено · версия '+snapshot.version;$('status').classList.remove('error');render()}catch(e){$('status').textContent='Нет связи: '+e.message;$('status').classList.add('error')}}$('connect').onclick=()=>{token=$('token').value.trim();if(token){sessionStorage.setItem('royal_clock_viewer',token);refresh()}};$('fullscreen').onclick=()=>document.documentElement.requestFullscreen?.();setInterval(()=>{if(token){if(snapshot)render();refresh()}},1000);if(token)refresh();
</script></body></html>
""".trimIndent()
