local key = KEYS[1]
local now = tonumber(ARGV[1])
local windowStart = tonumber(ARGV[2])
local maxRequests = tonumber(ARGV[3])
local windowSeconds = tonumber(ARGV[4])
local requestId = ARGV[5]

-- 移除窗口外的旧记录
redis.call('ZREMRANGEBYSCORE', key, 0, windowStart)

-- 统计当前窗口内的请求数
local count = redis.call('ZCOUNT', key, windowStart, now)

if count >= maxRequests then
    return 0
end

-- 记录本次请求
redis.call('ZADD', key, now, requestId)
redis.call('EXPIRE', key, windowSeconds + 10)

return 1
