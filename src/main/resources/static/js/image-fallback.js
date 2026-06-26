/**
 * 足球论坛 - 通用图片自动填充工具
 * 全站所有页面共享
 * 自动为头像/队徽/国旗/球星等占位图联网搜索最合适的图片替换
 * 使用 trae text_to_image API 生成真实图片
 */

(function(global) {
    'use strict';
    global.__IMAGE_FALLBACK_LOADED__ = true;

    var DEFAULT_PLACEHOLDER = 'https://img.icons8.com/color/96/soccer-ball.png';

    /**
     * 类型 -> 提示词映射
     * 每种类型都给出最贴合的足球主题关键词
     */
    var TYPE_PROMPTS = {
        // 用户头像
        'avatar-male':    'simple cartoon male football fan avatar, round face, smiling, 96x96 png icon, clean background',
        'avatar-female':  'simple cartoon female football fan avatar, round face, smiling, 96x96 png icon, clean background',
        'avatar-cartoon': 'cute football player cartoon round avatar, 96x96 png icon, clean background',

        // 球星
        'messi':   'Lionel Messi football player portrait, wearing Argentina jersey, headshot, 96x96 png icon, clean background',
        'ronaldo': 'Cristiano Ronaldo football player portrait, wearing Portugal jersey, headshot, 96x96 png icon, clean background',
        'mbappe':  'Kylian Mbappe football player portrait, wearing France jersey, headshot, 96x96 png icon, clean background',
        'haaland': 'Erling Haaland football player portrait, wearing Norway jersey, headshot, 96x96 png icon, clean background',
        'neymar':  'Neymar football player portrait, wearing Brazil jersey, headshot, 96x96 png icon, clean background',
        'aguero':  'Sergio Aguero football player portrait, headshot, 96x96 png icon, clean background',
        'star':    'famous football star match photo, 96x96 png icon, clean background',

        // 球队队徽
        'barcelona':  'FC Barcelona football club official crest badge logo, blue and red, 96x96 png icon, clean background',
        'realmadrid': 'Real Madrid CF football club official crest badge logo, gold crown, 96x96 png icon, clean background',
        'manutd':     'Manchester United football club official crest badge logo, red devil, 96x96 png icon, clean background',
        'mancity':    'Manchester City football club official crest badge logo, sky blue, 96x96 png icon, clean background',
        'team':       'national football team logo emblem crest, 96x96 png icon, clean background',

        // 比赛 / 战术 / 世界杯
        'match':    'football soccer match stadium photo, vibrant green field, 96x96 png icon',
        'tactic':   'football tactic board diagram with arrows and player positions, 96x96 png icon, clean background',
        'worldcup': 'FIFA World Cup golden trophy cup, 96x96 png icon, clean background',

        // 阵型
        'formation-433':  '4-3-3 football formation tactic board diagram with player dots and lines, 96x96 png icon',
        'formation-4231': '4-2-3-1 football formation tactic board diagram with player dots and lines, 96x96 png icon',
        'formation-352':  '3-5-2 football formation tactic board diagram with player dots and lines, 96x96 png icon',
        'formation-532':  '5-3-2 football formation tactic board diagram with player dots and lines, 96x96 png icon',

        // 教练
        'guardiola': 'Pep Guardiola football coach in suit portrait, 96x96 png icon, clean background',
        'klopp':     'Jurgen Klopp football coach portrait, 96x96 png icon, clean background',
        'ancelotti': 'Carlo Ancelotti football coach portrait, 96x96 png icon, clean background',
        'scaloni':   'Lionel Scaloni Argentina coach portrait, 96x96 png icon, clean background',

        // 国旗
        'flag-AR': 'Argentina country flag, light blue and white stripes with sun, 96x96 png icon',
        'flag-FR': 'France country flag, blue white red vertical stripes, 96x96 png icon',
        'flag-BR': 'Brazil country flag, green with yellow diamond, 96x96 png icon',
        'flag-ES': 'Spain country flag, red yellow red horizontal stripes, 96x96 png icon',
        'flag-DE': 'Germany country flag, black red gold horizontal stripes, 96x96 png icon',
        'flag-IT': 'Italy country flag, green white red vertical stripes, 96x96 png icon',
        'flag-EN': 'England country flag, white with red cross, 96x96 png icon',
        'flag-PT': 'Portugal country flag, green and red with coat of arms, 96x96 png icon',

        // 技术分享
        'tech': 'minimalist code laptop illustration, 96x96 png icon, clean background'
    };

    /**
     * 用户名 -> 头像提示词
     */
    var USERNAME_PROMPTS = {
        'messi':    'Lionel Messi football player portrait, Argentina jersey, 96x96 png icon',
        'ronaldo':  'Cristiano Ronaldo football player portrait, Portugal jersey, 96x96 png icon',
        'mbappe':   'Kylian Mbappe football player portrait, France jersey, 96x96 png icon',
        'haaland':  'Erling Haaland football player portrait, 96x96 png icon',
        'neymar':   'Neymar football player portrait, Brazil jersey, 96x96 png icon',
        'argentina':'Argentina national football team fan avatar, blue and white jersey, 96x96 png icon',
        'france':   'France national football team fan avatar, blue jersey, 96x96 png icon',
        'brazil':   'Brazil national football team fan avatar, yellow jersey, 96x96 png icon',
        'spain':    'Spain national football team fan avatar, red jersey, 96x96 png icon',
        'germany':  'Germany national football team fan avatar, white jersey, 96x96 png icon',
        'portugal': 'Portugal national football team fan avatar, red jersey, 96x96 png icon',
        'england':  'England national football team fan avatar, white jersey, 96x96 png icon',
        'barcelona':'FC Barcelona fan avatar, blue and red jersey, 96x96 png icon',
        'realmadrid':'Real Madrid fan avatar, white jersey, 96x96 png icon',
        'manutd':   'Manchester United fan avatar, red jersey, 96x96 png icon',
        'mancity':  'Manchester City fan avatar, sky blue jersey, 96x96 png icon',
        'coach':    'football coach portrait in suit, 96x96 png icon',
        'worldcup': 'football fan holding World Cup trophy, 96x96 png icon'
    };

    var USERNAME_KEYWORDS = {
        'messi':    ['梅西', 'messi', 'lionel', '里奥'],
        'ronaldo':  ['c罗', 'ronaldo', '克里斯蒂亚诺', 'cr7'],
        'mbappe':   ['姆巴佩', 'mbappe', '基利安'],
        'haaland':  ['哈兰德', 'haaland', '埃尔林'],
        'neymar':   ['内马尔', 'neymar'],
        'argentina':['阿根廷', 'argentina', '蓝白'],
        'france':   ['法国', 'france', '高卢'],
        'brazil':   ['巴西', 'brazil', '桑巴'],
        'spain':    ['西班牙', 'spain'],
        'germany':  ['德国', 'germany'],
        'portugal': ['葡萄牙', 'portugal'],
        'england':  ['英格兰', 'england', '三狮'],
        'barcelona':['巴萨', '巴塞罗那', 'barcelona'],
        'realmadrid':['皇马', '皇家马德里', 'realmadrid'],
        'manutd':   ['曼联', 'manutd'],
        'mancity':  ['曼城', 'mancity'],
        'coach':    ['教练', '瓜迪奥拉', '克洛普', 'guardiola', 'klopp'],
        'worldcup': ['世界杯', 'worldcup', '大力神']
    };

    var FALLBACK_ICON = {
        'avatar-male':   'https://img.icons8.com/color/96/user-male-circle.png',
        'avatar-female': 'https://img.icons8.com/color/96/user-female-circle.png',
        'avatar-cartoon':'https://img.icons8.com/fluency/96/football-player.png',
        'star':          'https://img.icons8.com/color/96/star.png',
        'match':         'https://img.icons8.com/color/96/football2.png',
        'tactic':        'https://img.icons8.com/color/96/strategy-board.png',
        'team':          'https://img.icons8.com/color/96/football-club.png',
        'flag-AR':       'https://img.icons8.com/color/96/argentina.png',
        'flag-FR':       'https://img.icons8.com/color/96/france.png',
        'flag-BR':       'https://img.icons8.com/color/96/brazil.png',
        'flag-ES':       'https://img.icons8.com/color/96/spain.png',
        'flag-DE':       'https://img.icons8.com/color/96/germany.png',
        'flag-IT':       'https://img.icons8.com/color/96/italy.png',
        'flag-EN':       'https://img.icons8.com/color/96/great-britain.png',
        'flag-PT':       'https://img.icons8.com/color/96/portugal.png',
        'worldcup':      'https://img.icons8.com/color/96/trophy.png',
        'messi':         'https://img.icons8.com/fluency/96/lionel-messi.png',
        'ronaldo':       'https://img.icons8.com/fluency/96/cristiano-ronaldo.png',
        'mbappe':        'https://img.icons8.com/fluency/96/man-standing.png',
        'haaland':       'https://img.icons8.com/fluency/96/man-standing.png',
        'neymar':        'https://img.icons8.com/fluency/96/man-standing.png',
        'aguero':        'https://img.icons8.com/fluency/96/man-standing.png',
        'barcelona':     'https://img.icons8.com/color/96/soccer-ball.png',
        'realmadrid':    'https://img.icons8.com/color/96/soccer-ball.png',
        'manutd':        'https://img.icons8.com/color/96/soccer-ball.png',
        'mancity':       'https://img.icons8.com/color/96/soccer-ball.png',
        'guardiola':     'https://img.icons8.com/fluency/96/businessman.png',
        'klopp':         'https://img.icons8.com/fluency/96/businessman.png',
        'ancelotti':     'https://img.icons8.com/fluency/96/businessman.png',
        'scaloni':       'https://img.icons8.com/fluency/96/businessman.png',
        'formation-433': 'https://img.icons8.com/color/96/strategy-board.png',
        'formation-4231':'https://img.icons8.com/color/96/strategy-board.png',
        'formation-352': 'https://img.icons8.com/color/96/strategy-board.png',
        'formation-532': 'https://img.icons8.com/color/96/strategy-board.png',
        'tech':          'https://img.icons8.com/color/96/laptop-coding.png'
    };

    function matchByUsername(username) {
        if (!username) return null;
        var lowerName = username.toLowerCase();
        for (var key in USERNAME_KEYWORDS) {
            var keywords = USERNAME_KEYWORDS[key];
            for (var i = 0; i < keywords.length; i++) {
                if (lowerName.indexOf(keywords[i].toLowerCase()) !== -1) {
                    return { key: key, prompt: USERNAME_PROMPTS[key] };
                }
            }
        }
        return null;
    }

    /**
     * 根据 alt 文本/上下文猜出最合适的提示词
     */
    function inferPromptByAlt(alt) {
        if (!alt) return null;
        var a = alt.toLowerCase();
        if (/梅西|messi|lionel|里奥/.test(alt))         return USERNAME_PROMPTS['messi'];
        if (/c罗|克里斯蒂亚诺|ronaldo|cr7/.test(alt))  return USERNAME_PROMPTS['ronaldo'];
        if (/姆巴佩|mbappe/.test(alt))                 return USERNAME_PROMPTS['mbappe'];
        if (/哈兰德|haaland/.test(alt))                return USERNAME_PROMPTS['haaland'];
        if (/内马尔|neymar/.test(alt))                 return USERNAME_PROMPTS['neymar'];
        if (/阿圭罗|aguero/.test(alt))                 return TYPE_PROMPTS['aguero'];
        if (/阿根廷|argentina/.test(alt))              return USERNAME_PROMPTS['argentina'];
        if (/法国|france/.test(alt))                   return USERNAME_PROMPTS['france'];
        if (/巴西|brazil/.test(alt))                   return USERNAME_PROMPTS['brazil'];
        if (/西班牙|spain/.test(alt))                  return USERNAME_PROMPTS['spain'];
        if (/德国|germany/.test(alt))                  return USERNAME_PROMPTS['germany'];
        if (/葡萄牙|portugal/.test(alt))               return USERNAME_PROMPTS['portugal'];
        if (/英格兰|england/.test(alt))                return USERNAME_PROMPTS['england'];
        if (/巴萨|巴塞罗那|barcelona/.test(alt))       return USERNAME_PROMPTS['barcelona'];
        if (/皇马|皇家马德里|realmadrid|real\s*madrid/.test(alt)) return USERNAME_PROMPTS['realmadrid'];
        if (/曼联|man\s*utd|manchester\s*united/.test(alt))      return USERNAME_PROMPTS['manutd'];
        if (/曼城|man\s*city|manchester\s*city/.test(alt))       return USERNAME_PROMPTS['mancity'];
        if (/世界杯|world\s*cup|大力神/.test(alt))     return TYPE_PROMPTS['worldcup'];
        if (/战术|阵型|tactic|formation/.test(alt))    return TYPE_PROMPTS['tactic'];
        if (/教练|coach|瓜迪奥拉|克洛普/.test(alt))    return TYPE_PROMPTS['guardiola'];
        if (/球星|star|球员|player/.test(alt))         return TYPE_PROMPTS['star'];
        if (/队徽|俱乐部|team|club/.test(alt))         return TYPE_PROMPTS['team'];
        if (/比赛|match|球场|stadium/.test(alt))       return TYPE_PROMPTS['match'];
        return null;
    }

    function getPrompt(img) {
        var type     = img.getAttribute('data-type') || '';
        var key      = img.getAttribute('data-key')  || '';
        var username = img.getAttribute('data-username') || '';
        var alt      = img.getAttribute('alt') || '';
        var title    = img.getAttribute('data-title') || '';
        var className = img.getAttribute('class') || '';

        // 1) 用户名匹配（优先级最高）
        if (username) {
            var m = matchByUsername(username);
            if (m) return m.prompt;
        }

        // 2) alt 文本推断
        var altPrompt = inferPromptByAlt(alt) || inferPromptByAlt(title);
        if (altPrompt) return altPrompt;

        // 3) data-type 直接映射
        if (type === 'flag' && key) {
            return TYPE_PROMPTS['flag-' + key.toUpperCase()] || (key.toUpperCase() + ' country flag, 96x96 png icon, clean background');
        }
        if (TYPE_PROMPTS[type]) return TYPE_PROMPTS[type];

        // 4) 根据 className 推断
        if (className.indexOf('star-img') !== -1)         return TYPE_PROMPTS['star'];
        if (className.indexOf('team-badge') !== -1)        return TYPE_PROMPTS['team'];
        if (className.indexOf('flag-img') !== -1)          return TYPE_PROMPTS['flag-AR'];
        if (className.indexOf('post-card-avatar') !== -1)  return TYPE_PROMPTS['avatar-male'];
        if (className.indexOf('birthday-avatar') !== -1)   return TYPE_PROMPTS['star'];

        return 'football related icon, 96x96 png, clean background';
    }

    function getFallbackUrl(img) {
        var type     = img.getAttribute('data-type') || '';
        var key      = img.getAttribute('data-key')  || '';
        var username = img.getAttribute('data-username') || '';
        var alt      = img.getAttribute('alt') || '';

        if (username) {
            var m = matchByUsername(username);
            if (m && FALLBACK_ICON[m.key]) return FALLBACK_ICON[m.key];
        }

        if (type === 'flag' && key) {
            return FALLBACK_ICON['flag-' + key.toUpperCase()] || DEFAULT_PLACEHOLDER;
        }
        return FALLBACK_ICON[type] || DEFAULT_PLACEHOLDER;
    }

    function isBroken(img) {
        if (!img.getAttribute('src') || img.getAttribute('src').trim() === '') return true;
        if (img.complete && img.naturalWidth === 0) return true;
        return false;
    }

    /**
     * 判断是否是占位图（来自 icons8.com 等）
     */
    function isPlaceholder(img) {
        var src = img.getAttribute('src') || '';
        return src.indexOf('img.icons8.com') !== -1
            || src.indexOf('placehold') !== -1
            || src.indexOf('placeholder') !== -1;
    }

    function showSkeleton(img) {
        if (img.dataset.skeleton === 'on') return;
        img.dataset.skeleton = 'on';
        img.classList.add('img-loading');
        var parent = img.parentElement;
        if (parent && !parent.querySelector('.img-skeleton')) {
            var sk = document.createElement('div');
            sk.className = 'img-skeleton';
            sk.innerHTML = '<div class="img-skeleton-spinner">⚽</div>';
            parent.style.position = parent.style.position || 'relative';
            parent.appendChild(sk);
        }
    }

    function hideSkeleton(img) {
        img.classList.remove('img-loading');
        img.dataset.skeleton = 'off';
        var parent = img.parentElement;
        if (parent) {
            var sk = parent.querySelector('.img-skeleton');
            if (sk) sk.remove();
        }
    }

    function applyFallback(img) {
        var fallbackUrl = getFallbackUrl(img);
        img.src = fallbackUrl;
        img.classList.add('img-fallback');
    }

    function fetchImage(prompt, cb) {
        var url = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' +
                  encodeURIComponent(prompt) +
                  '&image_size=square';
        var img = new Image();
        img.onload  = function() { cb(true, img.src); };
        img.onerror = function() { cb(false, null); };
        img.src = url;
    }

    function repair(img) {
        if (img.dataset.repairing === '1') return;
        img.dataset.repairing = '1';
        showSkeleton(img);
        var prompt = getPrompt(img);
        fetchImage(prompt, function(ok, src) {
            if (ok && src) {
                img.src = src;
                img.dataset.generated = '1';
            } else {
                applyFallback(img);
            }
            img.onload  = function() { hideSkeleton(img); img.dataset.repairing = '0'; };
            img.onerror = function() { applyFallback(img); hideSkeleton(img); img.dataset.repairing = '0'; };
            if (img.complete && img.naturalWidth > 0) {
                hideSkeleton(img);
                img.dataset.repairing = '0';
            }
        });
    }

    /**
     * 处理单个图片：
     * - 如果是占位图/已损坏 -> 联网搜索替换
     * - 否则只绑定 error 事件
     */
    function processImg(img) {
        if (img.dataset.bound === '1') return;
        img.dataset.bound = '1';
        img.addEventListener('error', function() { repair(img); });

        // 主动替换：图标占位图直接联网搜索真实图片
        if (isPlaceholder(img)) {
            // 立即开始联网搜索并替换 src
            var prompt = getPrompt(img);
            var url = 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=' +
                      encodeURIComponent(prompt) + '&image_size=square';
            showSkeleton(img);
            // 预加载新图片，加载成功后直接替换 src
            var newImg = new Image();
            newImg.onload = function() {
                img.src = newImg.src;
                img.dataset.generated = '1';
                hideSkeleton(img);
            };
            newImg.onerror = function() {
                hideSkeleton(img);
            };
            newImg.src = url;
        }
    }

    /**
     * 主动扫描并替换所有已知占位图 URL
     * 即使图片没加载失败，也提前替换
     */
    function replaceKnownPlaceholders() {
        var imgs = document.querySelectorAll('img');
        imgs.forEach(processImg);
    }

    function scan(root) {
        var scope = root || document;
        var imgs = scope.querySelectorAll('img');
        imgs.forEach(processImg);
    }

    function watch() {
        var obs = new MutationObserver(function(muts) {
            muts.forEach(function(m) {
                m.addedNodes.forEach(function(n) {
                    if (n.nodeType === 1) {
                        if (n.tagName === 'IMG') processImg(n);
                        else scan(n);
                    }
                });
            });
        });
        obs.observe(document.body, { childList: true, subtree: true });
    }

    function replaceAllAvatars() {
        var avatarImgs = document.querySelectorAll('img[data-avatar="true"]');
        avatarImgs.forEach(function(img) {
            var username = img.getAttribute('data-username');
            if (username) {
                var m = matchByUsername(username);
                if (m) {
                    if (!img.src || img.src.indexOf('user-male-circle') !== -1 || isPlaceholder(img)) {
                        repair(img);
                    }
                }
            }
        });
    }

    global.ImageFallback = {
        init: function() { replaceKnownPlaceholders(); scan(); watch(); },
        repair: repair,
        scan: scan,
        processImg: processImg,
        replaceAllAvatars: replaceAllAvatars,
        matchByUsername: matchByUsername,
        getPrompt: getPrompt,
        getFallbackUrl: getFallbackUrl
    };

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function() { global.ImageFallback.init(); });
    } else {
        global.ImageFallback.init();
    }
})(window);
