package org.example.yiqispringboot.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.yiqispringboot.entity.Favorite;
import org.example.yiqispringboot.mapper.FavoriteMapper;
import org.example.yiqispringboot.service.FavoriteService;
import org.springframework.stereotype.Service;

/**
 * 收藏Service实现
 */
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {
}






