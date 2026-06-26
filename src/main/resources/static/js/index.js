$(function(){
    initPostCards();
    initQuickPostForm();
    initRankingList();
    initLikeButtons();
});

function initPostCards() {
    var cards = document.querySelectorAll('.post-card');
    cards.forEach(function(card, index) {
        card.style.opacity = '0';
        card.style.transform = 'translateY(20px)';
        setTimeout(function() {
            card.style.transition = 'all 0.3s ease';
            card.style.opacity = '1';
            card.style.transform = 'translateY(0)';
        }, index * 60);
    });
}

function initQuickPostForm() {
    var titleInput = document.getElementById('postTitle');
    var contentInput = document.getElementById('postContent');
    var publishBtn = document.getElementById('publishBtn');
    
    if (!titleInput || !contentInput || !publishBtn) return;
    
    var updateButtonState = function() {
        var hasContent = titleInput.value.trim() && contentInput.value.trim();
        publishBtn.disabled = !hasContent;
        publishBtn.style.opacity = hasContent ? '1' : '0.5';
    };
    
    titleInput.addEventListener('input', updateButtonState);
    contentInput.addEventListener('input', updateButtonState);
    
    updateButtonState();
}

function initRankingList() {
    var items = document.querySelectorAll('.ranking-item');
    items.forEach(function(item) {
        item.addEventListener('mouseenter', function() {
            var rank = this.querySelector('.ranking-rank');
            if (rank) {
                rank.style.transform = 'scale(1.1)';
            }
        });
        item.addEventListener('mouseleave', function() {
            var rank = this.querySelector('.ranking-rank');
            if (rank) {
                rank.style.transform = 'scale(1)';
            }
        });
    });
}

function initLikeButtons() {
    var likeButtons = document.querySelectorAll('.like-btn');
    likeButtons.forEach(function(btn) {
        btn.addEventListener('click', function(e) {
            e.stopPropagation();
            var countSpan = this.querySelector('.meta-count');
            if (countSpan) {
                countSpan.style.transition = 'all 0.3s ease';
            }
        });
    });
}

function showToast(message, type) {
    var existingToast = document.querySelector('.toast');
    if (existingToast) {
        existingToast.remove();
    }
    
    var toast = document.createElement('div');
    toast.className = 'toast toast-' + (type || 'success');
    toast.innerHTML = '<span class="toast-icon">' + (type === 'error' ? '❌' : '✅') + '</span><span class="toast-text">' + message + '</span>';
    document.body.appendChild(toast);
    
    setTimeout(function() {
        toast.style.transition = 'all 0.3s ease';
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100px)';
        setTimeout(function() {
            toast.remove();
        }, 300);
    }, 3000);
}

function validatePostForm() {
    var title = document.getElementById('postTitle').value;
    var content = document.getElementById('postContent').value;
    var btn = document.getElementById('publishBtn');
    
    if (!title.trim()) {
        showToast('请输入帖子标题！', 'error');
        return false;
    }
    if (title.length > 100) {
        showToast('标题不能超过100个字符！', 'error');
        return false;
    }
    if (!content.trim()) {
        showToast('请输入帖子内容！', 'error');
        return false;
    }
    if (content.length > 5000) {
        showToast('内容不能超过5000个字符！', 'error');
        return false;
    }
    
    btn.classList.add('loading');
    btn.disabled = true;
    
    return true;
}

function clearPostForm() {
    var titleInput = document.getElementById('postTitle');
    var contentInput = document.getElementById('postContent');
    
    if (titleInput) titleInput.value = '';
    if (contentInput) contentInput.value = '';
    
    initQuickPostForm();
}

function previewPost() {
    var title = document.getElementById('postTitle').value;
    var content = document.getElementById('postContent').value;
    
    if (!title.trim() && !content.trim()) {
        showToast('请先输入内容！', 'error');
        return;
    }
    
    showToast('预览功能开发中...', 'success');
}

function updatePublishButton() {
    var titleInput = document.getElementById('postTitle');
    var contentInput = document.getElementById('postContent');
    var publishBtn = document.getElementById('publishBtn');
    
    if (titleInput && contentInput && publishBtn) {
        var hasContent = titleInput.value.trim() && contentInput.value.trim();
        publishBtn.disabled = !hasContent;
    }
}