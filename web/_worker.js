const ALLOWED_REGIONS = new Set(['west', 'europe', 'east']);

export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname.startsWith('/api/aodp/')) {
      if (request.method === 'OPTIONS') {
        return new Response(null, {
          status: 204,
          headers: {
            'Access-Control-Allow-Origin': '*',
            'Access-Control-Allow-Methods': 'GET, OPTIONS',
            'Access-Control-Allow-Headers': 'Content-Type, Accept',
          },
        });
      }

      if (request.method !== 'GET') {
        return new Response(JSON.stringify({ error: 'Método não permitido.' }), {
          status: 405,
          headers: { 'Content-Type': 'application/json; charset=utf-8' },
        });
      }

      const rest = url.pathname.slice('/api/aodp/'.length);
      const slashIdx = rest.indexOf('/');
      if (slashIdx <= 0) {
        return new Response(JSON.stringify({ error: 'Rota inválida da API Albion Data.' }), {
          status: 400,
          headers: { 'Content-Type': 'application/json; charset=utf-8' },
        });
      }

      const region = rest.slice(0, slashIdx).toLowerCase();
      const targetPath = rest.slice(slashIdx + 1);
      if (!ALLOWED_REGIONS.has(region) || !targetPath) {
        return new Response(JSON.stringify({ error: 'Servidor Albion inválido.' }), {
          status: 403,
          headers: { 'Content-Type': 'application/json; charset=utf-8' },
        });
      }

      const targetUrl = `https://${region}.albion-online-data.com/${targetPath}${url.search}`;
      try {
        const upstream = await fetch(targetUrl, {
          method: 'GET',
          headers: {
            Accept: 'application/json',
            'Accept-Encoding': 'gzip, deflate, br',
            'User-Agent': 'AlbionNexusCloudflarePages/1.0',
          },
        });

        const body = await upstream.arrayBuffer();
        return new Response(body, {
          status: upstream.status,
          headers: {
            'Content-Type': upstream.headers.get('Content-Type') || 'application/json; charset=utf-8',
            'Access-Control-Allow-Origin': '*',
            'Cache-Control': 'public, max-age=60',
          },
        });
      } catch {
        return new Response(
          JSON.stringify({ error: 'Falha ao consultar a API Albion Online Data Project.' }),
          {
            status: 502,
            headers: {
              'Content-Type': 'application/json; charset=utf-8',
              'Access-Control-Allow-Origin': '*',
            },
          }
        );
      }
    }

    return env.ASSETS.fetch(request);
  },
};
