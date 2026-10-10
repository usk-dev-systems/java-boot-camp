package com.example.shinsei.service;

import com.example.shinsei.dto.RequestTypeForm;
import com.example.shinsei.dto.RequestTypeResponse;
import com.example.shinsei.entity.RequestType;
import com.example.shinsei.exception.ConflictException;
import com.example.shinsei.exception.ResourceNotFoundException;
import com.example.shinsei.repository.ApprovalRequestRepository;
import com.example.shinsei.repository.RequestTypeRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RequestTypeService {

    private static final Logger log = LoggerFactory.getLogger(RequestTypeService.class);

    private final RequestTypeRepository requestTypeRepository;
    private final ApprovalRequestRepository approvalRequestRepository;

    public RequestTypeService(RequestTypeRepository requestTypeRepository, ApprovalRequestRepository approvalRequestRepository) {
        this.requestTypeRepository = requestTypeRepository;
        this.approvalRequestRepository = approvalRequestRepository;
    }

    public List<RequestTypeResponse> findAll() {
        return requestTypeRepository.findAllByOrderByIdAsc().stream().map(RequestTypeResponse::from).toList();
    }

    public RequestTypeResponse findById(Long id) {
        return RequestTypeResponse.from(getRequestType(id));
    }

    @Transactional
    public RequestTypeResponse create(RequestTypeForm form) {
        if (requestTypeRepository.existsByCode(form.getCode())) {
            throw new ConflictException("申請種別のコード " + form.getCode() + " はすでに使われています");
        }
        RequestType requestType = new RequestType(form.getCode(), form.getName(), form.getRequiresAmount(),
                form.getRequiresPeriod());
        requestTypeRepository.save(requestType);
        log.info("申請種別を登録しました: code={}", requestType.getCode());
        return RequestTypeResponse.from(requestType);
    }

    @Transactional
    public RequestTypeResponse update(Long id, RequestTypeForm form) {
        RequestType requestType = getRequestType(id);
        if (requestTypeRepository.existsByCodeAndIdNot(form.getCode(), id)) {
            throw new ConflictException("申請種別のコード " + form.getCode() + " はすでに使われています");
        }
        requestType.update(form.getCode(), form.getName(), form.getRequiresAmount(), form.getRequiresPeriod());
        log.info("申請種別を更新しました: id={}, code={}", id, requestType.getCode());
        return RequestTypeResponse.from(requestType);
    }

    @Transactional
    public void delete(Long id) {
        RequestType requestType = getRequestType(id);
        // 使われている申請がある種別は削除できない（R-18）
        if (approvalRequestRepository.existsByRequestTypeId(id)) {
            throw new ConflictException("この申請種別を使った申請があるため削除できません");
        }
        requestTypeRepository.delete(requestType);
        log.info("申請種別を削除しました: id={}, code={}", id, requestType.getCode());
    }

    private RequestType getRequestType(Long id) {
        return requestTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("申請種別（ID: " + id + "）が見つかりません"));
    }
}
