package kr.ikhan.api.inquiry;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 새 문의 알림. 지금은 로그만 남긴다.
 * 알림 채널(이메일 / 카카오 알림톡 / 텔레그램)이 정해지면 여기에 연결한다.
 */
@Slf4j
@Component
public class InquiryNotifier {
    public void notifyNew(Inquiry inquiry) {
        log.info("New inquiry #{} [{} / {}] from {} ({})", inquiry.getId(), inquiry.getSite(), inquiry.getType(),
                inquiry.getName(), inquiry.getCountry());
    }
}
